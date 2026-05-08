package com.jeff.ticketing.event.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeff.ticketing.event.entity.Venue;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VenueMapper extends BaseMapper<Venue> {
}
