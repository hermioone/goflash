package com.goflash.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.goflash.api.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
