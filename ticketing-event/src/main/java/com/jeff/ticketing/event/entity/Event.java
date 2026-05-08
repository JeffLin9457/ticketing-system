package com.jeff.ticketing.event.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jeff.ticketing.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.jeff.ticketing.event.enums.EventStatus;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("event")
public class Event extends BaseEntity {

    private Long venueId;

    private String title;

    private String posterUrl;

    private String description;

    private LocalDateTime eventDate;

    private LocalDateTime saleStartTime;

    private EventStatus status;
}
