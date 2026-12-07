package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@TableName("rbac_roles")
public class Role {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String name;
    private String label;
    private String description;
    @JsonIgnore
    private Boolean systemed;
    @TableField("deletedAt")
    private LocalDateTime deletedAt;

    @TableField(exist = false)
    private List<Permission> permissions = new ArrayList<>();
}
