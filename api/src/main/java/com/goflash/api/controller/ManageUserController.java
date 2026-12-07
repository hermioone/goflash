package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.goflash.api.common.DeleteRequest;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.User;
import com.goflash.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "用户管理")
@SaCheckPermission("user.manage")
@RestController
@RequestMapping("/api/manage/users")
@RequiredArgsConstructor
public class ManageUserController {
    private final UserService userService;

    @Operation(summary = "用户分页查询")
    @GetMapping
    public PageResult<User> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String permission,
            @RequestParam(required = false) Boolean actived,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String trashed,
            @RequestParam(required = false) String orderBy) {
        return userService.paginate(page, limit, role, permission, actived, username, email, trashed, orderBy);
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{item}")
    public User detail(@PathVariable("item") String item) {
        return userService.detail(item);
    }

    @Operation(summary = "新增用户")
    @PostMapping
    public User store(@RequestBody Map<String, Object> body) {
        return userService.create(body);
    }

    @Operation(summary = "更新用户")
    @PatchMapping
    public User update(@RequestBody Map<String, Object> body) {
        return userService.update(body);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping
    public Map<String, Object> delete(@RequestBody DeleteRequest req) {
        userService.delete(req.getItems(), req.getTrash());
        return Map.of("result", true);
    }

    @Operation(summary = "恢复回收站用户")
    @PatchMapping("/restore")
    public Map<String, Object> restore(@RequestBody DeleteRequest req) {
        userService.restore(req.getItems());
        return Map.of("result", true);
    }
}
