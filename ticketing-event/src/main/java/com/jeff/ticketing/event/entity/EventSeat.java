package com.jeff.ticketing.event.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jeff.ticketing.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("event_seat")
public class EventSeat extends BaseEntity {

    private Long eventId;

    private Long venueSeatId;

    private String section;

    private String seatLabel;

    private BigDecimal price;
}
