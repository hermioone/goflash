package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("shop_deal_categories")
public class DealCategory {
    @TableField("dealId")
    private String dealId;
    @TableField("categoryId")
    private String categoryId;
}
