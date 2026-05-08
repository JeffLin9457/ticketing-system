package com.jeff.ticketing.event.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jeff.ticketing.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("venue_seat")
public class VenueSeat extends BaseEntity {

    private Long venueId;

    private String section;

    private String seatLabel;
}
