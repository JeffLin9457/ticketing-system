package com.jeff.ticketing.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventCreateRequest {

    @NotNull(message = "場館 ID 不可為空")
    private Long venueId;

    @NotBlank(message = "活動名稱不可為空")
    private String title;

    private String posterUrl;

    private String description;

    @NotNull(message = "演出日期不可為空")
    private LocalDateTime eventDate;

    @NotNull(message = "開賣時間不可為空")
    private LocalDateTime saleStartTime;
}
