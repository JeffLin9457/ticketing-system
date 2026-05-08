package com.jeff.ticketing.event.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VenueCreateRequest {

    @NotBlank(message = "場館名稱不可為空")
    private String name;

    private String address;
}
