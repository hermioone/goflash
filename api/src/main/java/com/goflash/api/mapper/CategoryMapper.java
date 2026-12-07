package com.goflash.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.goflash.api.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
