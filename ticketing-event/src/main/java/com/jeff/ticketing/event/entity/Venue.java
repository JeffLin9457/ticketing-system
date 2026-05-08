package com.jeff.ticketing.event.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jeff.ticketing.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("venue")
public class Venue extends BaseEntity {

    private String name;

    private String address;

    private Integer totalSeats;
}
