package com.jeff.ticketing.event.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeff.ticketing.event.entity.EventSeat;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EventSeatMapper extends BaseMapper<EventSeat> {
}
