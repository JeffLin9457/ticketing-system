package com.jeff.ticketing.event.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventUpdateRequest {

    private String title;

    private String posterUrl;

    private String description;

    private LocalDateTime eventDate;

    private LocalDateTime saleStartTime;
}
