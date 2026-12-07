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
@TableName("users")
public class User {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String nickname;
    private String username;
    @JsonIgnore
    private String password;
    private String phone;
    private String email;
    private Boolean actived;
    @TableField("isCreator")
    private Boolean isCreator;
    private Double earned;
    private Double redeemed;
    @TableField("createdAt")
    private LocalDateTime createdAt;
    @TableField("updatedAt")
    private LocalDateTime updatedAt;
    @TableField("deletedAt")
    private LocalDateTime deletedAt;

    @TableField(exist = false)
    private List<Double> coupons = new ArrayList<>();
    @TableField(exist = false)
    private Boolean trashed;
    @TableField(exist = false)
    private Media avatar;
    @TableField(exist = false)
    private List<Role> roles = new ArrayList<>();
    @TableField(exist = false)
    private List<Permission> permissions = new ArrayList<>();
}
