package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("shop_orders")
public class Order {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String numerical;
    private Double amount;
    private Boolean status;
    @JsonIgnore
    @TableField("brandId")
    private String brandId;
    @JsonIgnore
    @TableField("dealId")
    private String dealId;
    @JsonIgnore
    @TableField("storeId")
    private String storeId;
    @JsonIgnore
    @TableField("userId")
    private String userId;
    @TableField("createdAt")
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private Brand brand;
    @TableField(exist = false)
    private Deal deal;
    @TableField(exist = false)
    private Store store;
    @TableField(exist = false)
    private User user;
}
