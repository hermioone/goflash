package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.goflash.api.entity.User;
import com.goflash.api.service.AuthService;
import com.goflash.api.service.MailCaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@Tag(name = "Auth操作", description = "用户登录、登出、注册、邮件验证码及 Google OAuth2")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final MailCaptchaService mailCaptchaService;

    @Operation(summary = "通过用户名/邮箱/手机号 + 密码登录")
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        String credential = body.getOrDefault("credential", body.get("username"));
        return authService.login(credential, body.get("password"));
    }

    @Operation(summary = "通过邮箱 + 验证码登录")
    @PostMapping("/email-login")
    public Map<String, Object> loginByEmail(@RequestBody Map<String, String> body) {
        return authService.loginByEmail(body.get("email"), body.get("code"));
    }

    @Operation(summary = "Google OAuth2 授权跳转")
    @GetMapping("/google")
    public void googleLogin(HttpServletResponse response) throws IOException {
        response.sendRedirect(authService.buildGoogleAuthUrl());
    }

    @Operation(summary = "Google OAuth2 回调登录")
    @GetMapping("/google/callback")
    public Map<String, Object> googleCallback(@RequestParam("code") String code) {
        return authService.loginByGoogle(code);
    }

    @Operation(summary = "用户登出")
    @SaCheckLogin
    @PostMapping("/logout")
    public Map<String, Object> logout() {
        return authService.logout();
    }

    @Operation(summary = "通过用户名 + 密码注册")
    @PostMapping("/register")
    public User register(@RequestBody Map<String, String> body) {
        return authService.register(body.get("username"), body.get("nickname"), body.get("password"));
    }

    @Operation(summary = "通过邮箱 + 验证码注册")
    @PostMapping("/email-register")
    public User registerByEmail(@RequestBody Map<String, String> body) {
        return authService.registerByEmail(body.get("email"), body.get("code"), body.get("username"), body.get("password"));
    }

    @Operation(summary = "通过验证码找回密码")
    @PatchMapping("/retrieve-password")
    public User retrievePassword(@RequestBody Map<String, String> body) {
        String credential = body.getOrDefault("credential", body.get("email"));
        return authService.retrievePassword(credential, body.get("code"), body.get("password"));
    }

    @Operation(summary = "通过邮箱验证码找回密码")
    @PatchMapping("/retrieve-password-email")
    public User retrievePasswordByEmail(@RequestBody Map<String, String> body) {
        return authService.retrievePassword(body.get("email"), body.get("code"), body.get("password"));
    }

    @Operation(summary = "发送登录邮件验证码")
    @PostMapping("/send-login-email")
    public Map<String, Object> sendLoginEmail(@RequestBody Map<String, String> body) {
        return mailCaptchaService.sendEmailCaptcha(body.get("email"), "login");
    }

    @Operation(summary = "发送注册邮件验证码")
    @PostMapping("/send-register-email")
    public Map<String, Object> sendRegisterEmail(@RequestBody Map<String, String> body) {
        return mailCaptchaService.sendEmailCaptcha(body.get("email"), "register");
    }

    @Operation(summary = "发送找回密码邮件验证码")
    @PostMapping({"/send-retrieve-password-email", "/send-retrieve-password"})
    public Map<String, Object> sendRetrievePasswordEmail(@RequestBody Map<String, String> body) {
        String email = body.getOrDefault("email", body.get("credential"));
        return mailCaptchaService.sendEmailCaptcha(email, "retrieve-password");
    }
}
