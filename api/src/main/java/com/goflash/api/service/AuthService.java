package com.goflash.api.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.goflash.api.common.ApiException;
import com.goflash.api.config.AppProperties;
import com.goflash.api.entity.User;
import com.goflash.api.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper userMapper;
    private final UserService userService;
    private final MailCaptchaService mailCaptchaService;
    private final CouponService couponService;
    private final RbacService rbacService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AppProperties appProperties;
    private final RestTemplate restTemplate;

    public Map<String, Object> login(String credential, String password) {
        User user = userService.findByCredential(credential);
        if (user == null || !Boolean.TRUE.equals(user.getActived()) || !passwordEncoder.matches(password, user.getPassword())) {
            throw ApiException.unauthorized("Unauthorized");
        }
        StpUtil.login(user.getId());
        return Map.of("token", StpUtil.getTokenValue());
    }

    public Map<String, Object> loginByEmail(String email, String code) {
        mailCaptchaService.verifyCode(email, code, "login");
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, email)
                .isNull(User::getDeletedAt)
                .last("LIMIT 1"));
        if (user == null || !Boolean.TRUE.equals(user.getActived())) {
            throw ApiException.unauthorized("User not found or inactive");
        }
        StpUtil.login(user.getId());
        return Map.of("token", StpUtil.getTokenValue());
    }

    public Map<String, Object> logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout();
        }
        return Map.of("msg", "logout_success");
    }

    public User register(String username, String nickname, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw ApiException.badRequest("username and password are required");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username)) > 0) {
            throw ApiException.badRequest("Username already exists");
        }
        double registerCoupon = couponService.getDouble("register", 15);
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setNickname(nickname != null ? nickname : username);
        user.setPassword(passwordEncoder.encode(password));
        user.setActived(true);
        user.setIsCreator(false);
        user.setEarned(registerCoupon);
        user.setRedeemed(registerCoupon);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        rbacService.assignDefaultUserRole(user.getId());
        return userService.hydrate(user);
    }

    public User registerByEmail(String email, String code, String username, String password) {
        mailCaptchaService.verifyCode(email, code, "register");
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getEmail, email)) > 0) {
            throw ApiException.badRequest("Email already registered");
        }
        String uname = (username != null && !username.isBlank())
                ? username
                : "user_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String rawPwd = (password != null && !password.isBlank())
                ? password
                : UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        double registerCoupon = couponService.getDouble("register", 15);
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(uname);
        user.setNickname(uname);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPwd));
        user.setActived(true);
        user.setIsCreator(false);
        user.setEarned(registerCoupon);
        user.setRedeemed(registerCoupon);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        rbacService.assignDefaultUserRole(user.getId());
        return userService.hydrate(user);
    }

    public User retrievePassword(String credentialOrEmail, String code, String newPassword) {
        mailCaptchaService.verifyCode(credentialOrEmail, code, "retrieve-password");
        User user = userService.findByCredential(credentialOrEmail);
        if (user == null) {
            throw ApiException.forbidden("user not exists of credential " + credentialOrEmail);
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return userService.hydrate(user);
    }

    public User boundEmail(String userId, String email, String code) {
        try {
            mailCaptchaService.verifyCode(email, code, "account-bound");
        } catch (ApiException e) {
            throw new ApiException(HttpStatus.FORBIDDEN, 2002, "new email captcha code is error");
        }
        User user = userMapper.selectById(userId);
        if (user == null) throw ApiException.notFound("User not found");
        user.setEmail(email);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return userService.hydrate(user);
    }

    public String buildGoogleAuthUrl() {
        String clientId = appProperties.getGoogle().getClientId();
        if (clientId == null || clientId.isBlank()) {
            throw ApiException.badRequest("Google OAuth is not configured (GOOGLE_CLIENT_ID missing)");
        }
        String redirectUri = resolveGoogleRedirectUri();
        return UriComponentsBuilder.fromHttpUrl("https://accounts.google.com/o/oauth2/v2/auth")
                .queryParam("response_type", "code")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("scope", "profile email")
                .build().toUriString();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> loginByGoogle(String code) {
        if (code == null || code.isBlank()) {
            throw ApiException.unauthorized("Missing Google authorization code");
        }
        String clientId = appProperties.getGoogle().getClientId();
        String clientSecret = appProperties.getGoogle().getClientSecret();
        if (clientId == null || clientId.isBlank() || clientSecret == null || clientSecret.isBlank()) {
            throw ApiException.badRequest("Google OAuth is not configured");
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("code", code);
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);
            form.add("redirect_uri", resolveGoogleRedirectUri());
            form.add("grant_type", "authorization_code");

            ResponseEntity<Map> tokenResp = restTemplate.postForEntity(
                    "https://oauth2.googleapis.com/token",
                    new HttpEntity<>(form, headers),
                    Map.class);
            Map<String, Object> tokenBody = tokenResp.getBody();
            if (tokenBody == null || !tokenBody.containsKey("access_token")) {
                throw ApiException.unauthorized("Failed to exchange Google token");
            }
            String accessToken = String.valueOf(tokenBody.get("access_token"));

            ResponseEntity<Map> userResp = restTemplate.getForEntity(
                    "https://www.googleapis.com/oauth2/v3/userinfo?access_token=" + accessToken,
                    Map.class);
            Map<String, Object> gUser = userResp.getBody();
            if (gUser == null || gUser.get("email") == null) {
                throw ApiException.unauthorized("Failed to fetch Google user profile");
            }
            String email = String.valueOf(gUser.get("email"));
            String name = gUser.get("name") != null ? String.valueOf(gUser.get("name")) : email.split("@")[0];

            User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, email)
                    .isNull(User::getDeletedAt)
                    .last("LIMIT 1"));
            if (user == null) {
                double registerCoupon = couponService.getDouble("register", 15);
                user = new User();
                user.setId(UUID.randomUUID().toString());
                user.setUsername("g_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10));
                user.setNickname(name);
                user.setEmail(email);
                user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                user.setActived(true);
                user.setIsCreator(false);
                user.setEarned(registerCoupon);
                user.setRedeemed(registerCoupon);
                user.setCreatedAt(LocalDateTime.now());
                user.setUpdatedAt(LocalDateTime.now());
                userMapper.insert(user);
                rbacService.assignDefaultUserRole(user.getId());
            }
            StpUtil.login(user.getId());
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("token", StpUtil.getTokenValue());
            return res;
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Google OAuth login failed", e);
            throw ApiException.unauthorized("Google OAuth failed");
        }
    }

    private String resolveGoogleRedirectUri() {
        String appUrl = appProperties.getAppUrl();
        if (appUrl == null || appUrl.isBlank()) appUrl = "http://localhost:8080";
        if (!appUrl.startsWith("http://") && !appUrl.startsWith("https://")) {
            appUrl = "https://" + appUrl;
        }
        return appUrl.replaceAll("/+$", "") + "/google/login";
    }
}
