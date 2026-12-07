package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
@TableName(value = "rbac_permissions", autoResultMap = true)
public class Permission {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String name;
    private String label;
    private String description;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> rule;

    @TableField(exist = false)
    private List<Role> roles = new ArrayList<>();
}
