package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.*;
import com.goflash.api.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final MediaMapper mediaMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserPermissionMapper userPermissionMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final CouponService couponService;
    private final RbacService rbacService;
    private final BCryptPasswordEncoder passwordEncoder;

    public User findByCredential(String credential) {
        if (credential == null || credential.isBlank()) return null;
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
                .isNull(User::getDeletedAt)
                .and(w -> w.eq(User::getUsername, credential)
                        .or().eq(User::getEmail, credential)
                        .or().eq(User::getPhone, credential))
                .last("LIMIT 1"));
    }

    public User detail(String id) {
        User user = userMapper.selectById(id);
        if (user == null) throw ApiException.notFound("User not found");
        return hydrate(user);
    }

    public User updateNickname(String userId, String nickname) {
        User user = userMapper.selectById(userId);
        if (user == null) throw ApiException.notFound("User not found");
        if (nickname != null) {
            user.setNickname(nickname);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
        }
        return hydrate(user);
    }

    public User updatePassword(String userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) throw ApiException.notFound("User not found");
        if (oldPassword == null || !passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw ApiException.forbidden("Old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return hydrate(user);
    }

    public PageResult<User> paginate(long page, long limit, String roleId, String permissionId,
                                     Boolean actived, String username, String email, String trashed, String orderBy) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        if ("only".equalsIgnoreCase(trashed)) {
            qw.isNotNull(User::getDeletedAt);
        } else if (!"all".equalsIgnoreCase(trashed)) {
            qw.isNull(User::getDeletedAt);
        }
        if (actived != null) qw.eq(User::getActived, actived);
        if (username != null && !username.isBlank()) qw.like(User::getUsername, username);
        if (email != null && !email.isBlank()) qw.like(User::getEmail, email);

        if (roleId != null && !roleId.isBlank()) {
            List<String> userIds = userRoleMapper.selectList(
                            new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, roleId))
                    .stream().map(UserRole::getUserId).toList();
            if (userIds.isEmpty()) return PageResult.of(List.of(), 0, page, limit);
            qw.in(User::getId, userIds);
        }
        if (permissionId != null && !permissionId.isBlank()) {
            Set<String> userIds = new HashSet<>();
            userPermissionMapper.selectList(
                            new LambdaQueryWrapper<UserPermission>().eq(UserPermission::getPermissionId, permissionId))
                    .forEach(up -> userIds.add(up.getUserId()));
            List<String> rids = rolePermissionMapper.selectList(
                            new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getPermissionId, permissionId))
                    .stream().map(RolePermission::getRoleId).toList();
            if (!rids.isEmpty()) {
                userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>().in(UserRole::getRoleId, rids))
                        .forEach(ur -> userIds.add(ur.getUserId()));
            }
            if (userIds.isEmpty()) return PageResult.of(List.of(), 0, page, limit);
            qw.in(User::getId, userIds);
        }

        if ("updatedAt".equalsIgnoreCase(orderBy)) {
            qw.orderByDesc(User::getUpdatedAt);
        } else {
            qw.orderByDesc(User::getCreatedAt);
        }

        Page<User> p = userMapper.selectPage(new Page<>(page, limit), qw);
        p.getRecords().forEach(this::hydrate);
        return PageResult.of(p, p.getRecords());
    }

    @Transactional
    public User create(Map<String, Object> body) {
        String username = asString(body.get("username"));
        if (username == null || username.isBlank()) {
            username = "user_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username)) > 0) {
            throw ApiException.badRequest("Username already exists");
        }
        String rawPassword = asString(body.get("password"));
        if (rawPassword == null || rawPassword.isBlank()) {
            rawPassword = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        }

        double registerCoupon = couponService.getDouble("register", 15);
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setNickname(asString(body.get("nickname")));
        user.setEmail(asString(body.get("email")));
        user.setPhone(asString(body.get("phone")));
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setActived(body.get("actived") instanceof Boolean b ? b : true);
        user.setIsCreator(false);
        user.setEarned(registerCoupon);
        user.setRedeemed(registerCoupon);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);

        List<String> roleIds = asStringList(body.get("roles"));
        if (roleIds != null && !roleIds.isEmpty()) {
            replaceUserRoles(user.getId(), roleIds);
        } else {
            rbacService.assignDefaultUserRole(user.getId());
        }
        List<String> permIds = asStringList(body.get("permissions"));
        if (permIds != null) {
            replaceUserPermissions(user.getId(), permIds);
        }
        return hydrate(user);
    }

    @Transactional
    public User update(Map<String, Object> body) {
        String id = asString(body.get("id"));
        if (id == null) throw ApiException.badRequest("id is required");
        User user = userMapper.selectById(id);
        if (user == null) throw ApiException.notFound("User not found");

        if (body.containsKey("nickname")) user.setNickname(asString(body.get("nickname")));
        if (body.containsKey("username") && asString(body.get("username")) != null) {
            user.setUsername(asString(body.get("username")));
        }
        if (body.containsKey("email")) user.setEmail(asString(body.get("email")));
        if (body.containsKey("phone")) user.setPhone(asString(body.get("phone")));
        if (body.get("password") instanceof String pwd && !pwd.isBlank()) {
            user.setPassword(passwordEncoder.encode(pwd));
        }
        if (body.get("actived") instanceof Boolean b && !Boolean.TRUE.equals(user.getIsCreator())) {
            user.setActived(b);
        }
        if (body.get("reward") instanceof Number reward && reward.doubleValue() > 0) {
            user.setEarned((user.getEarned() == null ? 0 : user.getEarned()) + reward.doubleValue());
            user.setRedeemed((user.getRedeemed() == null ? 0 : user.getRedeemed()) + reward.doubleValue());
        }
        if (body.get("balance") instanceof Number balance && balance.doubleValue() > 0) {
            double next = Math.max(0, (user.getRedeemed() == null ? 0 : user.getRedeemed()) - balance.doubleValue());
            user.setRedeemed(next);
        }
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        if (body.containsKey("roles")) {
            replaceUserRoles(user.getId(), asStringList(body.get("roles")));
        }
        if (body.containsKey("permissions")) {
            replaceUserPermissions(user.getId(), asStringList(body.get("permissions")));
        }
        return hydrate(user);
    }

    @Transactional
    public void delete(List<String> ids, Boolean trash) {
        if (ids == null || ids.isEmpty()) return;
        for (String id : ids) {
            User user = userMapper.selectById(id);
            if (user == null) continue;
            if (Boolean.TRUE.equals(user.getIsCreator())) {
                throw ApiException.forbidden("Creator user cannot be deleted");
            }
            if (Boolean.TRUE.equals(trash)) {
                user.setDeletedAt(LocalDateTime.now());
                userMapper.updateById(user);
            } else {
                userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id));
                userPermissionMapper.delete(new LambdaQueryWrapper<UserPermission>().eq(UserPermission::getUserId, id));
                userMapper.deleteById(id);
            }
        }
    }

    public void restore(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        for (String id : ids) {
            User user = userMapper.selectById(id);
            if (user != null) {
                user.setDeletedAt(null);
                userMapper.updateById(user);
            }
        }
    }

    public User hydrate(User user) {
        if (user == null) return null;
        user.setTrashed(user.getDeletedAt() != null);
        user.setAvatar(mediaMapper.selectOne(new LambdaQueryWrapper<Media>()
                .eq(Media::getMemberId, user.getId()).last("LIMIT 1")));

        List<String> roleIds = userRoleMapper.selectList(
                        new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId()))
                .stream().map(UserRole::getRoleId).toList();
        List<Role> roles = roleIds.isEmpty() ? List.of() : roleMapper.selectBatchIds(roleIds);
        user.setRoles(roles);

        Set<String> permIds = new LinkedHashSet<>();
        userPermissionMapper.selectList(new LambdaQueryWrapper<UserPermission>().eq(UserPermission::getUserId, user.getId()))
                .forEach(up -> permIds.add(up.getPermissionId()));
        if (!roleIds.isEmpty()) {
            rolePermissionMapper.selectList(new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds))
                    .forEach(rp -> permIds.add(rp.getPermissionId()));
        }
        user.setPermissions(permIds.isEmpty() ? List.of() : permissionMapper.selectBatchIds(permIds));

        double couponValue = couponService.getDouble("value", 15);
        List<Double> coupons = new ArrayList<>();
        if (user.getRedeemed() != null && user.getRedeemed() > 0 && couponValue > 0) {
            int fullCount = (int) Math.floor(user.getRedeemed() / couponValue);
            for (int i = 0; i < fullCount; i++) coupons.add(couponValue);
            double rem = BigDecimal.valueOf(user.getRedeemed() % couponValue)
                    .setScale(2, RoundingMode.HALF_UP).doubleValue();
            if (rem > 0) coupons.add(rem);
        }
        user.setCoupons(coupons);
        return user;
    }

    private void replaceUserRoles(String userId, List<String> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        if (roleIds != null) {
            for (String rid : roleIds) userRoleMapper.insert(new UserRole(userId, rid));
        }
    }

    private void replaceUserPermissions(String userId, List<String> permIds) {
        userPermissionMapper.delete(new LambdaQueryWrapper<UserPermission>().eq(UserPermission::getUserId, userId));
        if (permIds != null) {
            for (String pid : permIds) userPermissionMapper.insert(new UserPermission(userId, pid));
        }
    }

    private String asString(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    @SuppressWarnings("unchecked")
    private List<String> asStringList(Object o) {
        if (o instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return null;
    }
}
