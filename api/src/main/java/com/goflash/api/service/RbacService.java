package com.goflash.api.service;

import cn.dev33.satoken.stp.StpInterface;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.*;
import com.goflash.api.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RbacService implements StpInterface {
    public static final String ROLE_USER = "custom-user";
    public static final String ROLE_ADMIN = "super-admin";
    public static final String ROLE_SHOP_MANAGER = "shop-manager";

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserPermissionMapper userPermissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        String userId = String.valueOf(loginId);
        User user = userMapper.selectById(userId);
        if (user == null) return List.of();

        List<String> roles = getRoleList(loginId, loginType);
        if (Boolean.TRUE.equals(user.getIsCreator()) || roles.contains(ROLE_ADMIN)) {
            return List.of("*", "system-manage");
        }

        Set<String> permIds = new LinkedHashSet<>();
        List<UserPermission> directPerms = userPermissionMapper.selectList(
                new LambdaQueryWrapper<UserPermission>().eq(UserPermission::getUserId, userId));
        directPerms.forEach(up -> permIds.add(up.getPermissionId()));

        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        if (!userRoles.isEmpty()) {
            List<String> roleIds = userRoles.stream().map(UserRole::getRoleId).toList();
            List<RolePermission> rolePerms = rolePermissionMapper.selectList(
                    new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds));
            rolePerms.forEach(rp -> permIds.add(rp.getPermissionId()));
        }

        if (permIds.isEmpty()) return List.of();
        List<Permission> perms = permissionMapper.selectBatchIds(permIds);
        List<String> names = new ArrayList<>();
        for (Permission p : perms) {
            names.add(p.getName());
            if ("system-manage".equals(p.getName())) {
                names.add("*");
            }
        }
        return names;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        String userId = String.valueOf(loginId);
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        if (userRoles.isEmpty()) return List.of();
        List<String> roleIds = userRoles.stream().map(UserRole::getRoleId).toList();
        return roleMapper.selectBatchIds(roleIds).stream()
                .filter(r -> r.getDeletedAt() == null)
                .map(Role::getName)
                .toList();
    }

    @Transactional
    public void syncSystemRbac(String superAdminUsername) {
        Map<String, Permission> permMap = new LinkedHashMap<>();
        List<Object[]> permDefs = List.of(
                new Object[]{"system-manage", "系统管理", "管理系统的所有功能", Map.of("action", "manage", "subject", "all")},
                new Object[]{"category.manage", "分类管理", "管理商品分类", Map.of("action", "manage", "subject", "CategoryEntity")},
                new Object[]{"store.manage", "联盟管理", "管理联盟商家", Map.of("action", "manage", "subject", "StoreEntity")},
                new Object[]{"brand.manage", "品牌管理", "管理商品品牌", Map.of("action", "manage", "subject", "BrandEntity")},
                new Object[]{"deal.manage", "商品管理", "管理商品", Map.of("action", "manage", "subject", "DealEntity")},
                new Object[]{"order.manage", "订单管理", "查看与导出订单", Map.of("action", "manage", "subject", "OrderEntity")},
                new Object[]{"order.owner", "个人订单", "查看个人订单", Map.of("action", "owner", "subject", "OrderEntity")},
                new Object[]{"banner.manage", "Banner管理", "管理广告Banner", Map.of("action", "manage", "subject", "BannerEntity")},
                new Object[]{"user.manage", "用户管理", "管理应用用户", Map.of("action", "manage", "subject", "UserEntity")},
                new Object[]{"role.manage", "角色管理", "管理角色", Map.of("action", "manage", "subject", "RoleEntity")},
                new Object[]{"permission.manage", "权限管理", "查看权限", Map.of("action", "manage", "subject", "PermissionEntity")},
                new Object[]{"media.manage", "文件管理", "管理上传文件", Map.of("action", "manage", "subject", "MediaEntity")}
        );
        for (Object[] def : permDefs) {
            String name = (String) def[0];
            Permission existing = permissionMapper.selectOne(new LambdaQueryWrapper<Permission>().eq(Permission::getName, name));
            if (existing == null) {
                Permission p = new Permission();
                p.setId(UUID.randomUUID().toString());
                p.setName(name);
                p.setLabel((String) def[1]);
                p.setDescription((String) def[2]);
                @SuppressWarnings("unchecked")
                Map<String, Object> rule = (Map<String, Object>) def[3];
                p.setRule(rule);
                permissionMapper.insert(p);
                permMap.put(name, p);
            } else {
                permMap.put(name, existing);
            }
        }

        Role userRole = ensureRole(ROLE_USER, "普通用户", "新用户的默认角色", List.of("order.owner"), permMap);
        Role adminRole = ensureRole(ROLE_ADMIN, "超级管理员", "拥有整个系统的管理权限", List.of("system-manage"), permMap);
        ensureRole(ROLE_SHOP_MANAGER, "shop manager", "manage shop module",
                List.of("category.manage", "store.manage", "brand.manage", "deal.manage", "order.manage", "banner.manage"), permMap);

        User superUser = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, superAdminUsername));
        if (superUser != null) {
            assignRoleIfAbsent(superUser.getId(), adminRole.getId());
        }
        // Ensure non-creator users have custom-user role
        List<User> allUsers = userMapper.selectList(null);
        for (User u : allUsers) {
            if (!Boolean.TRUE.equals(u.getIsCreator())) {
                assignRoleIfAbsent(u.getId(), userRole.getId());
            }
        }
    }

    public void assignDefaultUserRole(String userId) {
        Role userRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getName, ROLE_USER));
        if (userRole != null) {
            assignRoleIfAbsent(userId, userRole.getId());
        }
    }

    private Role ensureRole(String name, String label, String desc, List<String> permNames, Map<String, Permission> permMap) {
        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getName, name));
        if (role == null) {
            role = new Role();
            role.setId(UUID.randomUUID().toString());
            role.setName(name);
            role.setLabel(label);
            role.setDescription(desc);
            role.setSystemed(true);
            roleMapper.insert(role);
        }
        for (String pName : permNames) {
            Permission p = permMap.get(pName);
            if (p != null) {
                Long cnt = rolePermissionMapper.selectCount(new LambdaQueryWrapper<RolePermission>()
                        .eq(RolePermission::getRoleId, role.getId())
                        .eq(RolePermission::getPermissionId, p.getId()));
                if (cnt == 0) {
                    rolePermissionMapper.insert(new RolePermission(role.getId(), p.getId()));
                }
            }
        }
        return role;
    }

    private void assignRoleIfAbsent(String userId, String roleId) {
        Long cnt = userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId)
                .eq(UserRole::getRoleId, roleId));
        if (cnt == 0) {
            userRoleMapper.insert(new UserRole(userId, roleId));
        }
    }

    // ---- Role CRUD ----

    public PageResult<Role> paginateRoles(long page, long limit, String userId, String trashed) {
        LambdaQueryWrapper<Role> qw = new LambdaQueryWrapper<>();
        if ("only".equalsIgnoreCase(trashed)) {
            qw.isNotNull(Role::getDeletedAt);
        } else if (!"all".equalsIgnoreCase(trashed)) {
            qw.isNull(Role::getDeletedAt);
        }
        if (userId != null && !userId.isBlank()) {
            List<String> roleIds = userRoleMapper.selectList(
                            new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId))
                    .stream().map(UserRole::getRoleId).toList();
            if (roleIds.isEmpty()) return PageResult.of(List.of(), 0, page, limit);
            qw.in(Role::getId, roleIds);
        }
        Page<Role> p = roleMapper.selectPage(new Page<>(page, limit), qw);
        p.getRecords().forEach(this::hydrateRole);
        return PageResult.of(p, p.getRecords());
    }

    public Role roleDetail(String id) {
        Role r = roleMapper.selectById(id);
        if (r == null) throw ApiException.notFound("Role not found");
        return hydrateRole(r);
    }

    @Transactional
    public Role createRole(String name, String label, String description, List<String> permissionIds) {
        Role role = new Role();
        role.setId(UUID.randomUUID().toString());
        role.setName(name);
        role.setLabel(label);
        role.setDescription(description);
        role.setSystemed(false);
        roleMapper.insert(role);
        replaceRolePermissions(role.getId(), permissionIds);
        return hydrateRole(role);
    }

    @Transactional
    public Role updateRole(String id, String name, String label, String description, List<String> permissionIds) {
        Role role = roleMapper.selectById(id);
        if (role == null) throw ApiException.notFound("Role not found");
        if (Boolean.TRUE.equals(role.getSystemed())) {
            throw ApiException.forbidden("System role cannot be modified");
        }
        if (name != null) role.setName(name);
        if (label != null) role.setLabel(label);
        if (description != null) role.setDescription(description);
        roleMapper.updateById(role);
        if (permissionIds != null) {
            replaceRolePermissions(role.getId(), permissionIds);
        }
        return hydrateRole(role);
    }

    @Transactional
    public void deleteRoles(List<String> ids, Boolean trash) {
        if (ids == null || ids.isEmpty()) return;
        for (String id : ids) {
            Role role = roleMapper.selectById(id);
            if (role == null) continue;
            if (Boolean.TRUE.equals(role.getSystemed())) {
                throw ApiException.forbidden("System role cannot be deleted");
            }
            if (Boolean.TRUE.equals(trash)) {
                role.setDeletedAt(LocalDateTime.now());
                roleMapper.updateById(role);
            } else {
                rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
                userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, id));
                roleMapper.deleteById(id);
            }
        }
    }

    public void restoreRoles(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        for (String id : ids) {
            Role role = roleMapper.selectById(id);
            if (role != null) {
                role.setDeletedAt(null);
                roleMapper.updateById(role);
            }
        }
    }

    private void replaceRolePermissions(String roleId, List<String> permissionIds) {
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        if (permissionIds != null) {
            for (String pid : permissionIds) {
                rolePermissionMapper.insert(new RolePermission(roleId, pid));
            }
        }
    }

    private Role hydrateRole(Role role) {
        List<String> pids = rolePermissionMapper.selectList(
                        new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, role.getId()))
                .stream().map(RolePermission::getPermissionId).toList();
        role.setPermissions(pids.isEmpty() ? List.of() : permissionMapper.selectBatchIds(pids));
        return role;
    }

    // ---- Permission CRUD ----

    public PageResult<Permission> paginatePermissions(long page, long limit, String roleId) {
        LambdaQueryWrapper<Permission> qw = new LambdaQueryWrapper<>();
        if (roleId != null && !roleId.isBlank()) {
            List<String> pids = rolePermissionMapper.selectList(
                            new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId))
                    .stream().map(RolePermission::getPermissionId).toList();
            if (pids.isEmpty()) return PageResult.of(List.of(), 0, page, limit);
            qw.in(Permission::getId, pids);
        }
        Page<Permission> p = permissionMapper.selectPage(new Page<>(page, limit), qw);
        p.getRecords().forEach(this::hydratePermission);
        return PageResult.of(p, p.getRecords());
    }

    public Permission permissionDetail(String id) {
        Permission p = permissionMapper.selectById(id);
        if (p == null) throw ApiException.notFound("Permission not found");
        return hydratePermission(p);
    }

    private Permission hydratePermission(Permission perm) {
        List<String> rids = rolePermissionMapper.selectList(
                        new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getPermissionId, perm.getId()))
                .stream().map(RolePermission::getRoleId).toList();
        perm.setRoles(rids.isEmpty() ? List.of() : roleMapper.selectBatchIds(rids));
        return perm;
    }
}
