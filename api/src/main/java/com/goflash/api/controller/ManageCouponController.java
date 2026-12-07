package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.goflash.api.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "优惠券与折扣管理")
@SaCheckPermission("system-manage")
@RestController
@RequestMapping("/api/manage/shop/coupon")
@RequiredArgsConstructor
public class ManageCouponController {
    private final CouponService couponService;

    @Operation(summary = "获取优惠券与折扣配置")
    @GetMapping
    public Map<String, Object> info() {
        return couponService.getConfig();
    }

    @Operation(summary = "更新优惠券与折扣配置")
    @PostMapping
    public Map<String, Object> update(@RequestBody Map<String, Object> body) {
        return couponService.updateConfig(body);
    }
}
