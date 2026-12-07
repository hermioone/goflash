package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("shop_categories")
public class Category {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String name;
    private String icon;
    @TableField("customOrder")
    private Integer customOrder;
}
