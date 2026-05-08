package com.jeff.ticketing.event.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeff.ticketing.event.dto.*;

import java.util.List;

public interface EventService {

    Long createEvent(EventCreateRequest request);

    void updateEvent(Long eventId, EventUpdateRequest request);

    void publishEvent(Long eventId);

    void initEventSeats(Long eventId, EventSeatInitRequest request);

    List<EventSeatResponse> getEventSeats(Long eventId);

    // 公開 API（帶 Redis 快取）
    IPage<EventListResponse> listPublishedEvents(int page, int size);

    EventDetailResponse getEventDetail(Long eventId);
}
