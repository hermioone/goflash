package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("shop_deal_favorites")
public class DealFavorite {
    @TableField("dealId")
    private String dealId;
    @TableField("userId")
    private String userId;
}
