package com.jeff.ticketing.event.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeff.ticketing.common.dto.BaseResultCode;
import com.jeff.ticketing.common.exception.BusinessException;
import com.jeff.ticketing.event.dto.VenueCreateRequest;
import com.jeff.ticketing.event.dto.VenueDetailResponse;
import com.jeff.ticketing.event.entity.Venue;
import com.jeff.ticketing.event.entity.VenueSeat;
import com.jeff.ticketing.event.mapper.VenueMapper;
import com.jeff.ticketing.event.mapper.VenueSeatMapper;
import com.jeff.ticketing.event.service.VenueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class VenueServiceImpl implements VenueService {

    private final VenueMapper venueMapper;
    private final VenueSeatMapper venueSeatMapper;

    private static final Map<String, Integer> SECTION_SEAT_COUNT = Map.of(
            "VIP", 20,
            "A", 40,
            "B", 40
    );

    @Override
    public Long createVenue(VenueCreateRequest request) {
        Venue venue = new Venue();
        venue.setName(request.getName());
        venue.setAddress(request.getAddress());
        venue.setTotalSeats(0);
        venueMapper.insert(venue);
        return venue.getId();
    }

    @Override
    @Transactional
    public void initSeats(Long venueId) {
        Venue venue = venueMapper.selectById(venueId);
        if (venue == null) {
            throw new BusinessException(BaseResultCode.NOT_FOUND, "場館不存在");
        }

        long existingCount = venueSeatMapper.selectCount(
                new LambdaQueryWrapper<VenueSeat>().eq(VenueSeat::getVenueId, venueId));
        if (existingCount > 0) {
            throw new BusinessException(BaseResultCode.FAILURE, "場館座位已初始化");
        }

        List<VenueSeat> seats = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : SECTION_SEAT_COUNT.entrySet()) {
            String section = entry.getKey();
            int count = entry.getValue();
            for (int i = 1; i <= count; i++) {
                VenueSeat seat = new VenueSeat();
                seat.setVenueId(venueId);
                seat.setSection(section);
                seat.setSeatLabel(section + "-" + String.format("%02d", i));
                seats.add(seat);
            }
        }

        for (VenueSeat seat : seats) {
            venueSeatMapper.insert(seat);
        }

        venue.setTotalSeats(seats.size());
        venueMapper.updateById(venue);
    }

    @Override
    public VenueDetailResponse getVenueDetail(Long venueId) {
        Venue venue = venueMapper.selectById(venueId);
        if (venue == null) {
            throw new BusinessException(BaseResultCode.NOT_FOUND, "場館不存在");
        }

        List<VenueSeat> seats = venueSeatMapper.selectList(
                new LambdaQueryWrapper<VenueSeat>()
                        .eq(VenueSeat::getVenueId, venueId)
                        .orderByAsc(VenueSeat::getSection)
                        .orderByAsc(VenueSeat::getSeatLabel));

        VenueDetailResponse response = new VenueDetailResponse();
        response.setId(venue.getId());
        response.setName(venue.getName());
        response.setAddress(venue.getAddress());
        response.setTotalSeats(venue.getTotalSeats());
        response.setSeats(seats.stream().map(s -> {
            VenueDetailResponse.VenueSeatItem item = new VenueDetailResponse.VenueSeatItem();
            item.setId(s.getId());
            item.setSection(s.getSection());
            item.setSeatLabel(s.getSeatLabel());
            return item;
        }).toList());

        return response;
    }
}
