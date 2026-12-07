package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@TableName("shop_stores")
public class Store {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String name;
    private String script;
    @TableField("cashbackSetting")
    private Double cashbackSetting;
    private String country;
    @TableField("allianceName")
    private String allianceName;
    private String url;
    @JsonIgnore
    @TableField("logoId")
    private String logoId;
    @JsonIgnore
    @TableField("backgroundId")
    private String backgroundId;

    @TableField(exist = false)
    private Media logo;
    @TableField(exist = false)
    private Media background;
}
