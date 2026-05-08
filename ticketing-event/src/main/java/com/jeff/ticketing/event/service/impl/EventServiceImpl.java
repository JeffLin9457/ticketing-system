package com.jeff.ticketing.event.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeff.ticketing.common.dto.BaseResultCode;
import com.jeff.ticketing.common.exception.BusinessException;
import com.jeff.ticketing.event.dto.*;
import com.jeff.ticketing.event.entity.Event;
import com.jeff.ticketing.event.entity.EventSeat;
import com.jeff.ticketing.event.entity.Venue;
import com.jeff.ticketing.event.entity.VenueSeat;
import com.jeff.ticketing.event.enums.EventStatus;
import com.jeff.ticketing.event.mapper.EventMapper;
import com.jeff.ticketing.event.mapper.EventSeatMapper;
import com.jeff.ticketing.event.mapper.VenueMapper;
import com.jeff.ticketing.event.mapper.VenueSeatMapper;
import com.jeff.ticketing.event.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventMapper eventMapper;
    private final EventSeatMapper eventSeatMapper;
    private final VenueMapper venueMapper;
    private final VenueSeatMapper venueSeatMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String KEY_EVENT_LIST = "event:list:";
    private static final String KEY_EVENT_DETAIL = "event:detail:";
    private static final String KEY_EVENT_NULL = "event:null:";
    private static final String KEY_LOCK_DETAIL = "event:lock:detail:";
    private static final String KEY_LOCK_LIST = "event:lock:list:";

    private static final Duration BASE_TTL = Duration.ofMinutes(30);
    private static final Duration NULL_TTL = Duration.ofMinutes(5);
    private static final Duration LOCK_TTL = Duration.ofSeconds(10);
    private static final int MAX_RETRY = 3;
    private static final long RETRY_SLEEP_MS = 50;

    // ==================== 管理 API ====================

    @Override
    public Long createEvent(EventCreateRequest request) {
        Venue venue = venueMapper.selectById(request.getVenueId());
        if (venue == null) {
            throw new BusinessException(BaseResultCode.NOT_FOUND, "場館不存在");
        }

        Event event = new Event();
        event.setVenueId(request.getVenueId());
        event.setTitle(request.getTitle());
        event.setPosterUrl(request.getPosterUrl());
        event.setDescription(request.getDescription());
        event.setEventDate(request.getEventDate());
        event.setSaleStartTime(request.getSaleStartTime());
        event.setStatus(EventStatus.DRAFT);
        eventMapper.insert(event);

        // 刪除可能存在的空值佔位
        redisTemplate.delete(KEY_EVENT_NULL + event.getId());

        return event.getId();
    }

    @Override
    public void updateEvent(Long eventId, EventUpdateRequest request) {
        Event event = eventMapper.selectById(eventId);
        if (event == null) {
            throw new BusinessException(BaseResultCode.NOT_FOUND, "活動不存在");
        }
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BusinessException(BaseResultCode.FAILURE, "僅草稿狀態可編輯");
        }

        if (request.getTitle() != null) event.setTitle(request.getTitle());
        if (request.getPosterUrl() != null) event.setPosterUrl(request.getPosterUrl());
        if (request.getDescription() != null) event.setDescription(request.getDescription());
        if (request.getEventDate() != null) event.setEventDate(request.getEventDate());
        if (request.getSaleStartTime() != null) event.setSaleStartTime(request.getSaleStartTime());

        eventMapper.updateById(event);
    }

    @Override
    public void publishEvent(Long eventId) {
        Event event = eventMapper.selectById(eventId);
        if (event == null) {
            throw new BusinessException(BaseResultCode.NOT_FOUND, "活動不存在");
        }
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BusinessException(BaseResultCode.FAILURE, "僅草稿狀態可上架");
        }

        long seatCount = eventSeatMapper.selectCount(
                new LambdaQueryWrapper<EventSeat>().eq(EventSeat::getEventId, eventId));
        if (seatCount == 0) {
            throw new BusinessException(BaseResultCode.FAILURE, "請先初始化活動座位");
        }

        event.setStatus(EventStatus.PUBLISHED);
        eventMapper.updateById(event);

        // 預熱：主動寫入快取
        warmUpEventDetail(eventId);
        // 清除列表快取，讓下次查詢重建
        deleteListCache();

        log.info("活動上架並預熱快取完成, eventId={}", eventId);
    }

    @Override
    @Transactional
    public void initEventSeats(Long eventId, EventSeatInitRequest request) {
        Event event = eventMapper.selectById(eventId);
        if (event == null) {
            throw new BusinessException(BaseResultCode.NOT_FOUND, "活動不存在");
        }

        long existingCount = eventSeatMapper.selectCount(
                new LambdaQueryWrapper<EventSeat>().eq(EventSeat::getEventId, eventId));
        if (existingCount > 0) {
            throw new BusinessException(BaseResultCode.FAILURE, "活動座位已初始化");
        }

        // 建立 section -> price 對照表
        Map<String, BigDecimal> priceMap = new HashMap<>();
        for (SectionPriceItem item : request.getSectionPrices()) {
            priceMap.put(item.getSection(), item.getPrice());
        }

        // 查出場館所有座位
        List<VenueSeat> venueSeats = venueSeatMapper.selectList(
                new LambdaQueryWrapper<VenueSeat>().eq(VenueSeat::getVenueId, event.getVenueId()));
        if (venueSeats.isEmpty()) {
            throw new BusinessException(BaseResultCode.FAILURE, "場館尚未初始化座位");
        }

        for (VenueSeat vs : venueSeats) {
            BigDecimal price = priceMap.get(vs.getSection());
            if (price == null) {
                throw new BusinessException(BaseResultCode.FAILURE, "缺少區域 " + vs.getSection() + " 的票價設定");
            }
            EventSeat es = new EventSeat();
            es.setEventId(eventId);
            es.setVenueSeatId(vs.getId());
            es.setSection(vs.getSection());
            es.setSeatLabel(vs.getSeatLabel());
            es.setPrice(price);
            eventSeatMapper.insert(es);
        }
    }

    @Override
    public List<EventSeatResponse> getEventSeats(Long eventId) {
        List<EventSeat> seats = eventSeatMapper.selectList(
                new LambdaQueryWrapper<EventSeat>()
                        .eq(EventSeat::getEventId, eventId)
                        .orderByAsc(EventSeat::getSection)
                        .orderByAsc(EventSeat::getSeatLabel));

        return seats.stream().map(s -> {
            EventSeatResponse r = new EventSeatResponse();
            r.setId(s.getId());
            r.setVenueSeatId(s.getVenueSeatId());
            r.setSection(s.getSection());
            r.setSeatLabel(s.getSeatLabel());
            r.setPrice(s.getPrice());
            return r;
        }).toList();
    }

    // ==================== 公開 API（帶 Redis 快取） ====================

    @Override
    public IPage<EventListResponse> listPublishedEvents(int page, int size) {
        String cacheKey = KEY_EVENT_LIST + page + ":" + size;
        String lockKey = KEY_LOCK_LIST + page + ":" + size;

        // 先讀快取
        IPage<EventListResponse> cached = getListFromCache(cacheKey);
        if (cached != null) return cached;

        // Cache miss → 分散式鎖重建
        return rebuildListCache(cacheKey, lockKey, page, size);
    }

    @Override
    public EventDetailResponse getEventDetail(Long eventId) {
        String cacheKey = KEY_EVENT_DETAIL + eventId;
        String nullKey = KEY_EVENT_NULL + eventId;
        String lockKey = KEY_LOCK_DETAIL + eventId;

        // 檢查空值佔位（防穿透）
        if (Boolean.TRUE.equals(redisTemplate.hasKey(nullKey))) {
            throw new BusinessException(BaseResultCode.NOT_FOUND, "活動不存在");
        }

        // 先讀快取
        EventDetailResponse cached = getDetailFromCache(cacheKey);
        if (cached != null) return cached;

        // Cache miss → 分散式鎖重建
        return rebuildDetailCache(cacheKey, nullKey, lockKey, eventId);
    }

    // ==================== Redis 快取內部方法 ====================

    private IPage<EventListResponse> getListFromCache(String cacheKey) {
        try {
            Object raw = redisTemplate.opsForValue().get(cacheKey);
            if (raw != null) {
                String json = objectMapper.writeValueAsString(raw);
                return objectMapper.readValue(json, new TypeReference<CachedPage<EventListResponse>>() {});
            }
        } catch (Exception e) {
            log.warn("讀取活動列表快取失敗, key={}", cacheKey, e);
        }
        return null;
    }

    private EventDetailResponse getDetailFromCache(String cacheKey) {
        try {
            Object raw = redisTemplate.opsForValue().get(cacheKey);
            if (raw != null) {
                String json = objectMapper.writeValueAsString(raw);
                return objectMapper.readValue(json, EventDetailResponse.class);
            }
        } catch (Exception e) {
            log.warn("讀取活動詳情快取失敗, key={}", cacheKey, e);
        }
        return null;
    }

    /**
     * 分散式鎖重建列表快取（防擊穿）
     */
    private IPage<EventListResponse> rebuildListCache(String cacheKey, String lockKey, int page, int size) {
        boolean locked = Boolean.TRUE.equals(
                redisTemplate.opsForValue().setIfAbsent(lockKey, "1", LOCK_TTL));

        if (locked) {
            try {
                IPage<EventListResponse> result = queryListFromDb(page, size);
                setCache(cacheKey, result);
                return result;
            } finally {
                redisTemplate.delete(lockKey);
            }
        }

        // 沒拿到鎖 → 短暫重試
        for (int i = 0; i < MAX_RETRY; i++) {
            try { Thread.sleep(RETRY_SLEEP_MS); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
            IPage<EventListResponse> cached = getListFromCache(cacheKey);
            if (cached != null) return cached;
        }

        // 降級查 DB
        log.warn("列表快取重建鎖競爭失敗，降級查 DB, page={}, size={}", page, size);
        return queryListFromDb(page, size);
    }

    /**
     * 分散式鎖重建詳情快取（防擊穿）
     */
    private EventDetailResponse rebuildDetailCache(String cacheKey, String nullKey, String lockKey, Long eventId) {
        boolean locked = Boolean.TRUE.equals(
                redisTemplate.opsForValue().setIfAbsent(lockKey, "1", LOCK_TTL));

        if (locked) {
            try {
                EventDetailResponse result = queryDetailFromDb(eventId);
                if (result == null) {
                    // 防穿透：快取空值
                    redisTemplate.opsForValue().set(nullKey, "null", NULL_TTL);
                    throw new BusinessException(BaseResultCode.NOT_FOUND, "活動不存在");
                }
                setCache(cacheKey, result);
                return result;
            } finally {
                redisTemplate.delete(lockKey);
            }
        }

        // 沒拿到鎖 → 短暫重試
        for (int i = 0; i < MAX_RETRY; i++) {
            try { Thread.sleep(RETRY_SLEEP_MS); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
            // 再檢查空值佔位
            if (Boolean.TRUE.equals(redisTemplate.hasKey(nullKey))) {
                throw new BusinessException(BaseResultCode.NOT_FOUND, "活動不存在");
            }
            EventDetailResponse cached = getDetailFromCache(cacheKey);
            if (cached != null) return cached;
        }

        // 降級查 DB
        log.warn("詳情快取重建鎖競爭失敗，降級查 DB, eventId={}", eventId);
        EventDetailResponse result = queryDetailFromDb(eventId);
        if (result == null) {
            throw new BusinessException(BaseResultCode.NOT_FOUND, "活動不存在");
        }
        return result;
    }

    private IPage<EventListResponse> queryListFromDb(int page, int size) {
        Page<Event> pageParam = new Page<>(page, size);
        IPage<Event> eventPage = eventMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Event>()
                        .eq(Event::getStatus, EventStatus.PUBLISHED)
                        .orderByDesc(Event::getEventDate));

        Page<EventListResponse> resultPage = new Page<>(eventPage.getCurrent(), eventPage.getSize(), eventPage.getTotal());
        resultPage.setRecords(eventPage.getRecords().stream().map(e -> {
            EventListResponse r = new EventListResponse();
            r.setId(e.getId());
            r.setTitle(e.getTitle());
            r.setPosterUrl(e.getPosterUrl());
            r.setEventDate(e.getEventDate());
            r.setSaleStartTime(e.getSaleStartTime());
            r.setStatus(e.getStatus());
            Venue venue = venueMapper.selectById(e.getVenueId());
            r.setVenueName(venue != null ? venue.getName() : null);
            return r;
        }).toList());

        return resultPage;
    }

    private EventDetailResponse queryDetailFromDb(Long eventId) {
        Event event = eventMapper.selectById(eventId);
        if (event == null || event.getStatus() != EventStatus.PUBLISHED) {
            return null;
        }

        Venue venue = venueMapper.selectById(event.getVenueId());

        List<EventSeat> seats = eventSeatMapper.selectList(
                new LambdaQueryWrapper<EventSeat>()
                        .eq(EventSeat::getEventId, eventId)
                        .orderByAsc(EventSeat::getSection)
                        .orderByAsc(EventSeat::getSeatLabel));

        EventDetailResponse response = new EventDetailResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setPosterUrl(event.getPosterUrl());
        response.setDescription(event.getDescription());
        response.setVenueName(venue != null ? venue.getName() : null);
        response.setVenueAddress(venue != null ? venue.getAddress() : null);
        response.setEventDate(event.getEventDate());
        response.setSaleStartTime(event.getSaleStartTime());
        response.setStatus(event.getStatus());
        response.setSeats(seats.stream().map(s -> {
            EventDetailResponse.SeatInfo info = new EventDetailResponse.SeatInfo();
            info.setId(s.getId());
            info.setSection(s.getSection());
            info.setSeatLabel(s.getSeatLabel());
            info.setPrice(s.getPrice());
            return info;
        }).toList());

        return response;
    }

    /**
     * 寫入快取（TTL 加隨機抖動防雪崩）
     */
    private void setCache(String key, Object value) {
        try {
            long jitterSeconds = ThreadLocalRandom.current().nextLong(0, 300);
            Duration ttl = BASE_TTL.plusSeconds(jitterSeconds);
            redisTemplate.opsForValue().set(key, value, ttl);
        } catch (Exception e) {
            log.warn("寫入快取失敗, key={}", key, e);
        }
    }

    /**
     * 上架時預熱快取
     */
    private void warmUpEventDetail(Long eventId) {
        try {
            EventDetailResponse detail = queryDetailFromDb(eventId);
            if (detail != null) {
                setCache(KEY_EVENT_DETAIL + eventId, detail);
            }
        } catch (Exception e) {
            log.warn("預熱活動詳情快取失敗, eventId={}", eventId, e);
        }
    }

    /**
     * 清除列表快取（刪除 event:list:* 前綴的 key）
     */
    private void deleteListCache() {
        try {
            Set<String> keys = redisTemplate.keys(KEY_EVENT_LIST + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("清除列表快取失敗", e);
        }
    }

    /**
     * 用於 JSON 反序列化分頁結果的輔助類
     */
    @lombok.Data
    public static class CachedPage<T> extends Page<T> {
    }
}
