package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.goflash.api.common.DeleteRequest;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Permission;
import com.goflash.api.entity.Role;
import com.goflash.api.service.RbacService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "角色与权限管理")
@RestController
@RequestMapping("/api/manage/rbac")
@RequiredArgsConstructor
public class ManageRbacController {
    private final RbacService rbacService;

    @Operation(summary = "角色分页查询")
    @SaCheckPermission("role.manage")
    @GetMapping("/roles")
    public PageResult<Role> listRoles(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String user,
            @RequestParam(required = false) String trashed) {
        return rbacService.paginateRoles(page, limit, user, trashed);
    }

    @Operation(summary = "角色详情")
    @SaCheckPermission("role.manage")
    @GetMapping("/roles/{item}")
    public Role roleDetail(@PathVariable("item") String item) {
        return rbacService.roleDetail(item);
    }

    @Operation(summary = "新增角色")
    @SaCheckPermission("role.manage")
    @PostMapping("/roles")
    public Role createRole(@RequestBody Map<String, Object> body) {
        return rbacService.createRole(
                str(body.get("name")),
                str(body.get("label")),
                str(body.get("description")),
                asStringList(body.get("permissions")));
    }

    @Operation(summary = "更新角色")
    @SaCheckPermission("role.manage")
    @PatchMapping({"/roles", "/roles/"})
    public Role updateRole(@RequestBody Map<String, Object> body) {
        return rbacService.updateRole(
                str(body.get("id")),
                str(body.get("name")),
                str(body.get("label")),
                str(body.get("description")),
                body.containsKey("permissions") ? asStringList(body.get("permissions")) : null);
    }

    @Operation(summary = "批量删除角色")
    @SaCheckPermission("role.manage")
    @DeleteMapping({"/roles", "/roles/"})
    public Map<String, Object> deleteRoles(@RequestBody DeleteRequest req) {
        rbacService.deleteRoles(req.getItems(), req.getTrash());
        return Map.of("result", true);
    }

    @Operation(summary = "删除单个角色")
    @SaCheckPermission("role.manage")
    @DeleteMapping("/roles/{item}")
    public Map<String, Object> deleteRoleById(@PathVariable("item") String item) {
        rbacService.deleteRoles(List.of(item), false);
        return Map.of("result", true);
    }

    @Operation(summary = "恢复回收站角色")
    @SaCheckPermission("role.manage")
    @PatchMapping("/roles/restore")
    public Map<String, Object> restoreRoles(@RequestBody DeleteRequest req) {
        rbacService.restoreRoles(req.getItems());
        return Map.of("result", true);
    }

    @Operation(summary = "权限分页查询")
    @SaCheckPermission("permission.manage")
    @GetMapping("/permissions")
    public PageResult<Permission> listPermissions(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String role) {
        return rbacService.paginatePermissions(page, limit, role);
    }

    @Operation(summary = "权限详情")
    @SaCheckPermission("permission.manage")
    @GetMapping("/permissions/{item}")
    public Permission permissionDetail(@PathVariable("item") String item) {
        return rbacService.permissionDetail(item);
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private List<String> asStringList(Object o) {
        if (o instanceof List<?> list) return list.stream().map(String::valueOf).toList();
        return List.of();
    }
}
