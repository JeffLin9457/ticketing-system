package com.jeff.ticketing.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SectionPriceItem {

    @NotBlank(message = "區域不可為空")
    private String section;

    @NotNull(message = "票價不可為空")
    @Positive(message = "票價必須大於 0")
    private BigDecimal price;
}
