package com.jeff.ticketing.event.dto;

import com.jeff.ticketing.event.enums.EventStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class EventDetailResponse {

    private Long id;

    private String title;

    private String posterUrl;

    private String description;

    private String venueName;

    private String venueAddress;

    private LocalDateTime eventDate;

    private LocalDateTime saleStartTime;

    private EventStatus status;

    private List<SeatInfo> seats;

    @Data
    public static class SeatInfo {
        private Long id;
        private String section;
        private String seatLabel;
        private BigDecimal price;
    }
}
