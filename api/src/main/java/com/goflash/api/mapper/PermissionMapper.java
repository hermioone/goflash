package com.goflash.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.goflash.api.entity.Permission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
}
