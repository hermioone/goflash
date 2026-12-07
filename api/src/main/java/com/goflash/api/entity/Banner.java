package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("shop_banners")
public class Banner {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String name;
    private String link;
    @JsonIgnore
    @TableField("storeId")
    private String storeId;
    @TableField("discountInfo")
    private String discountInfo;
    @TableField("customOrder")
    private Integer customOrder;
    @TableField("createdAt")
    private LocalDateTime createdAt;
    @TableField("updatedAt")
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private Media image;
    @TableField(exist = false)
    private Store store;
}
