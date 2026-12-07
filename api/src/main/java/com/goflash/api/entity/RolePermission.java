package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("rbac_role_permissions")
public class RolePermission {
    @TableField("roleId")
    private String roleId;
    @TableField("permissionId")
    private String permissionId;
}
