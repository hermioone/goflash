package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.goflash.api.entity.Media;
import com.goflash.api.entity.User;
import com.goflash.api.service.AuthService;
import com.goflash.api.service.MailCaptchaService;
import com.goflash.api.service.MediaService;
import com.goflash.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "账户操作", description = "个人资料、改密、绑定邮箱、头像上传")
@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {
    private final UserService userService;
    private final AuthService authService;
    private final MailCaptchaService mailCaptchaService;
    private final MediaService mediaService;

    @Operation(summary = "查询账户信息")
    @SaCheckLogin
    @GetMapping({"/profile", "/profile/{item}"})
    public User profile(@PathVariable(value = "item", required = false) String item) {
        String targetId = (item != null && !item.isBlank() && !"{item}".equals(item))
                ? item
                : StpUtil.getLoginIdAsString();
        return userService.detail(targetId);
    }

    @Operation(summary = "修改账户昵称")
    @SaCheckLogin
    @PatchMapping
    public User update(@RequestBody Map<String, String> body) {
        return userService.updateNickname(StpUtil.getLoginIdAsString(), body.get("nickname"));
    }

    @Operation(summary = "重置密码")
    @SaCheckLogin
    @PatchMapping({"/reset-passowrd", "/reset-password"})
    public User resetPassword(@RequestBody Map<String, String> body) {
        return userService.updatePassword(StpUtil.getLoginIdAsString(), body.get("oldPassword"), body.get("password"));
    }

    @Operation(summary = "发送绑定邮箱验证码")
    @SaCheckLogin
    @PostMapping("/send-email-bound")
    public Map<String, Object> sendEmailBound(@RequestBody Map<String, String> body) {
        return mailCaptchaService.sendEmailCaptcha(body.get("email"), "account-bound");
    }

    @Operation(summary = "绑定或换绑邮箱")
    @SaCheckLogin
    @PatchMapping("/bound-email")
    public User boundEmail(@RequestBody Map<String, String> body) {
        return authService.boundEmail(StpUtil.getLoginIdAsString(), body.get("email"), body.get("code"));
    }

    @Operation(summary = "上传头像")
    @SaCheckLogin
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Media uploadAvatar(
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        MultipartFile target = image != null ? image : file;
        return mediaService.uploadAvatar(target, StpUtil.getLoginIdAsString());
    }

    @Operation(summary = "获取默认头像")
    @GetMapping("/avatar")
    public ResponseEntity<Resource> defaultAvatar() {
        return mediaService.loadDefaultAvatar();
    }
}
