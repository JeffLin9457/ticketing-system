package com.jeff.ticketing.event.dto;

import lombok.Data;

import java.util.List;

@Data
public class VenueDetailResponse {

    private Long id;

    private String name;

    private String address;

    private Integer totalSeats;

    private List<VenueSeatItem> seats;

    @Data
    public static class VenueSeatItem {
        private Long id;
        private String section;
        private String seatLabel;
    }
}
