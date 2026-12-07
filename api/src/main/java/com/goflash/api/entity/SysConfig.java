package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_configs")
public class SysConfig {
    @TableId("configKey")
    private String configKey;
    @TableField("configValue")
    private String configValue;
    @TableField("updatedAt")
    private LocalDateTime updatedAt;
}
