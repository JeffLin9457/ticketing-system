package com.jeff.ticketing.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeff.ticketing.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
