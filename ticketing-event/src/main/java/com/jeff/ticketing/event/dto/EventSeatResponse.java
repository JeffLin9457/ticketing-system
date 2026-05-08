package com.jeff.ticketing.event.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EventSeatResponse {

    private Long id;

    private Long venueSeatId;

    private String section;

    private String seatLabel;

    private BigDecimal price;
}
