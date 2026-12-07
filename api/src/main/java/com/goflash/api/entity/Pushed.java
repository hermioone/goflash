package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@TableName("user_pusheds")
public class Pushed {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    @JsonIgnore
    @TableField("dealId")
    private String dealId;

    @TableField(exist = false)
    private Deal deal;
}
