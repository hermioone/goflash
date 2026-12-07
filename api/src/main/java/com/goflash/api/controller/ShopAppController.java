package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Banner;
import com.goflash.api.entity.Category;
import com.goflash.api.entity.Deal;
import com.goflash.api.entity.Order;
import com.goflash.api.entity.Pushed;
import com.goflash.api.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "应用商城接口", description = "前台商品、分类、Banner、优惠券与个人订单")
@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
public class ShopAppController {
    private final CategoryService categoryService;
    private final DealService dealService;
    private final BannerService bannerService;
    private final CouponService couponService;
    private final OrderService orderService;

    @Operation(summary = "查询所有分类")
    @GetMapping("/categories")
    public List<Category> categories() {
        return categoryService.listAll();
    }

    @Operation(summary = "查询商品列表并分页")
    @GetMapping("/deals")
    public PageResult<Deal> deals(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String store,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Boolean isTop,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String orderBy) {
        return dealService.paginate(page, limit, category, store, brand, isTop, true, search, null, orderBy);
    }

    @Operation(summary = "收藏或取消收藏商品")
    @SaCheckLogin
    @PatchMapping("/deals/favorite/{id}")
    public Deal favoriteDeal(@PathVariable("id") String id) {
        return dealService.favorite(id, StpUtil.getLoginIdAsString(), false);
    }

    @Operation(summary = "取消收藏商品")
    @SaCheckLogin
    @DeleteMapping("/deals/favorite/{id}")
    public Deal cancelFavoriteDeal(@PathVariable("id") String id) {
        return dealService.favorite(id, StpUtil.getLoginIdAsString(), true);
    }

    @Operation(summary = "获取最新推送商品")
    @SaCheckLogin
    @GetMapping("/deals/pusheds")
    public List<Pushed> pushedDeals() {
        return dealService.getPushed();
    }

    @Operation(summary = "查询Banner数据")
    @GetMapping("/banners")
    public PageResult<Banner> banners(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit) {
        return bannerService.paginate(page, limit);
    }

    @Operation(summary = "获取优惠券与折扣设置")
    @GetMapping("/coupon")
    public Map<String, Object> coupon() {
        return couponService.getConfig();
    }

    @Operation(summary = "查询当前用户订单列表")
    @SaCheckLogin
    @GetMapping("/orders")
    public PageResult<Order> myOrders(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit) {
        return orderService.paginate(page, limit, StpUtil.getLoginIdAsString(), null, null);
    }
}
