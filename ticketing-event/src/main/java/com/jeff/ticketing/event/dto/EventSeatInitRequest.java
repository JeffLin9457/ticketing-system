package com.jeff.ticketing.event.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class EventSeatInitRequest {

    @NotEmpty(message = "區域票價不可為空")
    @Valid
    private List<SectionPriceItem> sectionPrices;
}
