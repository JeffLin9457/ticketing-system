package com.jeff.ticketing.event.controller.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeff.ticketing.common.dto.ApiResponse;
import com.jeff.ticketing.event.dto.EventDetailResponse;
import com.jeff.ticketing.event.dto.EventListResponse;
import com.jeff.ticketing.event.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/event")
@RequiredArgsConstructor
public class EventApiController {

    private final EventService eventService;

    @GetMapping("/list")
    public ApiResponse<IPage<EventListResponse>> listEvents(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(eventService.listPublishedEvents(page, size));
    }

    @GetMapping("/{eventId}")
    public ApiResponse<EventDetailResponse> getEventDetail(@PathVariable Long eventId) {
        return ApiResponse.success(eventService.getEventDetail(eventId));
    }
}
