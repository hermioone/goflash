package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("rbac_user_permissions")
public class UserPermission {
    @TableField("userId")
    private String userId;
    @TableField("permissionId")
    private String permissionId;
}
