package com.jeff.ticketing.event.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeff.ticketing.event.entity.Event;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EventMapper extends BaseMapper<Event> {
}
