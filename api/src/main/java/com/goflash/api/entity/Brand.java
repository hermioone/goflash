package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("shop_brands")
public class Brand {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String name;

    @TableField(exist = false)
    private Media logo;
}
