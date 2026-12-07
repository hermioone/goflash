package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("storage_medias")
public class Media {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    @JsonIgnore
    private String file;
    private String ext;
    @JsonIgnore
    @TableField("userId")
    private String userId;
    @JsonIgnore
    @TableField("memberId")
    private String memberId;
    @JsonIgnore
    @TableField("brandId")
    private String brandId;
    @JsonIgnore
    @TableField("dealId")
    private String dealId;
    @JsonIgnore
    @TableField("bannerId")
    private String bannerId;
    @TableField("createdAt")
    private LocalDateTime createdAt;
}
