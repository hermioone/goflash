package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("rbac_user_roles")
public class UserRole {
    @TableField("userId")
    private String userId;
    @TableField("roleId")
    private String roleId;
}
