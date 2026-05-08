package com.jeff.ticketing.event.controller.web;

import com.jeff.ticketing.common.dto.ApiResponse;
import com.jeff.ticketing.event.dto.VenueCreateRequest;
import com.jeff.ticketing.event.dto.VenueDetailResponse;
import com.jeff.ticketing.event.service.VenueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/web/event/venue")
@RequiredArgsConstructor
public class VenueWebController {

    private final VenueService venueService;

    @PostMapping
    public ApiResponse<Long> createVenue(@Valid @RequestBody VenueCreateRequest request) {
        return ApiResponse.success(venueService.createVenue(request));
    }

    @PostMapping("/{venueId}/seats/init")
    public ApiResponse<Void> initSeats(@PathVariable Long venueId) {
        venueService.initSeats(venueId);
        return ApiResponse.success();
    }

    @GetMapping("/{venueId}")
    public ApiResponse<VenueDetailResponse> getVenueDetail(@PathVariable Long venueId) {
        return ApiResponse.success(venueService.getVenueDetail(venueId));
    }
}
