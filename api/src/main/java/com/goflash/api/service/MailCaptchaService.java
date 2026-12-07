package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.goflash.api.common.ApiException;
import com.goflash.api.config.AppProperties;
import com.goflash.api.entity.Captcha;
import com.goflash.api.mapper.CaptchaMapper;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailCaptchaService {
    private static final int RATE_LIMIT_SECONDS = 60;
    private static final int EXPIRE_MINUTES = 30;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CaptchaMapper captchaMapper;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final AppProperties appProperties;

    @Value("${spring.mail.host:}")
    private String smtpHost;

    @Value("${spring.mail.username:}")
    private String smtpUser;

    public Map<String, Object> sendEmailCaptcha(String email, String action) {
        if (email == null || email.isBlank()) {
            throw ApiException.badRequest("email cannot be empty");
        }

        Captcha existing = captchaMapper.selectOne(new LambdaQueryWrapper<Captcha>()
                .eq(Captcha::getValue, email)
                .eq(Captcha::getAction, action)
                .orderByDesc(Captcha::getUpdatedAt)
                .last("LIMIT 1"));

        if (existing != null && existing.getUpdatedAt() != null) {
            long elapsed = Duration.between(existing.getUpdatedAt(), LocalDateTime.now()).getSeconds();
            if (elapsed < RATE_LIMIT_SECONDS) {
                throw ApiException.forbidden("Please wait " + (RATE_LIMIT_SECONDS - elapsed) + " seconds before requesting another code");
            }
        }

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        LocalDateTime now = LocalDateTime.now();
        if (existing == null) {
            Captcha c = new Captcha();
            c.setId(UUID.randomUUID().toString());
            c.setCode(code);
            c.setAction(action);
            c.setValue(email);
            c.setCreatedAt(now);
            c.setUpdatedAt(now);
            captchaMapper.insert(c);
        } else {
            existing.setCode(code);
            existing.setUpdatedAt(now);
            captchaMapper.updateById(existing);
        }

        String subject = resolveSubject(action);
        String html = buildEmailHtml(action, code);

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        boolean sent = false;
        if (mailSender != null && smtpHost != null && !smtpHost.isBlank()) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                String from = (appProperties.getSmtp().getFrom() != null && !appProperties.getSmtp().getFrom().isBlank())
                        ? appProperties.getSmtp().getFrom()
                        : smtpUser;
                helper.setFrom(from);
                helper.setTo(email);
                helper.setSubject(subject);
                helper.setText(html, true);
                mailSender.send(message);
                sent = true;
            } catch (Exception e) {
                log.error("Failed to send SMTP email to {}: {}", email, e.getMessage());
                throw ApiException.badRequest("Failed to send verification email: " + e.getMessage());
            }
        } else {
            log.warn("SMTP not configured (SMTP_HOST empty). Captcha for [{} / {}]: {}", action, email, code);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("result", true);
        result.put("sent", sent);
        return result;
    }

    public void verifyCode(String value, String code, String action) {
        if (value == null || code == null) {
            throw ApiException.forbidden("验证码错误");
        }
        Captcha item = captchaMapper.selectOne(new LambdaQueryWrapper<Captcha>()
                .eq(Captcha::getValue, value)
                .eq(Captcha::getCode, code)
                .eq(Captcha::getAction, action)
                .orderByDesc(Captcha::getUpdatedAt)
                .last("LIMIT 1"));
        if (item == null) {
            throw ApiException.forbidden("验证码错误");
        }
        if (item.getUpdatedAt() != null && item.getUpdatedAt().plusMinutes(EXPIRE_MINUTES).isBefore(LocalDateTime.now())) {
            throw ApiException.badRequest("验证码已过期请重新发送");
        }
    }

    private String resolveSubject(String action) {
        return switch (action) {
            case "register" -> "【User registration】Verification code";
            case "login" -> "【User login】Verification code";
            case "retrieve-password" -> "【Retrieve password】Verification code";
            case "reset-password" -> "【Reset password】Verification code";
            case "account-bound" -> "【Bind Email】Verification Code";
            default -> "【GoFlashDeals】Verification code";
        };
    }

    private String buildEmailHtml(String action, String code) {
        return """
                <div style="font-family: Arial, sans-serif; max-width: 520px; margin: 0 auto; padding: 24px; border: 1px solid #eee; border-radius: 8px;">
                  <h2 style="color: #1890ff; margin-top: 0;">GoFlashDeals</h2>
                  <p>Your verification code for <strong>%s</strong> is:</p>
                  <div style="font-size: 28px; font-weight: bold; letter-spacing: 6px; padding: 12px 16px; background: #f5f7fa; border-radius: 6px; text-align: center; margin: 16px 0;">
                    %s
                  </div>
                  <p style="color: #666; font-size: 13px;">This code is valid for 30 minutes. If you did not request this, please ignore this email.</p>
                </div>
                """.formatted(action, code);
    }
}
