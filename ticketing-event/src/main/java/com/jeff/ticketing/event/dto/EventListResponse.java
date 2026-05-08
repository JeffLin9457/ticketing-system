package com.jeff.ticketing.event.dto;

import com.jeff.ticketing.event.enums.EventStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventListResponse {

    private Long id;

    private String title;

    private String posterUrl;

    private String venueName;

    private LocalDateTime eventDate;

    private LocalDateTime saleStartTime;

    private EventStatus status;
}
