package com.jeff.ticketing.event.service;

import com.jeff.ticketing.event.dto.VenueCreateRequest;
import com.jeff.ticketing.event.dto.VenueDetailResponse;

public interface VenueService {

    Long createVenue(VenueCreateRequest request);

    void initSeats(Long venueId);

    VenueDetailResponse getVenueDetail(Long venueId);
}
