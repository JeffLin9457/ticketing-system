package com.jeff.ticketing.event.controller.web;

import com.jeff.ticketing.common.dto.ApiResponse;
import com.jeff.ticketing.event.dto.*;
import com.jeff.ticketing.event.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/web/event")
@RequiredArgsConstructor
public class EventWebController {

    private final EventService eventService;

    @PostMapping
    public ApiResponse<Long> createEvent(@Valid @RequestBody EventCreateRequest request) {
        return ApiResponse.success(eventService.createEvent(request));
    }

    @PutMapping("/{eventId}")
    public ApiResponse<Void> updateEvent(@PathVariable Long eventId, @RequestBody EventUpdateRequest request) {
        eventService.updateEvent(eventId, request);
        return ApiResponse.success();
    }

    @PostMapping("/{eventId}/publish")
    public ApiResponse<Void> publishEvent(@PathVariable Long eventId) {
        eventService.publishEvent(eventId);
        return ApiResponse.success();
    }

    @PostMapping("/{eventId}/seats/init")
    public ApiResponse<Void> initEventSeats(@PathVariable Long eventId, @Valid @RequestBody EventSeatInitRequest request) {
        eventService.initEventSeats(eventId, request);
        return ApiResponse.success();
    }

    @GetMapping("/{eventId}/seats")
    public ApiResponse<List<EventSeatResponse>> getEventSeats(@PathVariable Long eventId) {
        return ApiResponse.success(eventService.getEventSeats(eventId));
    }
}
