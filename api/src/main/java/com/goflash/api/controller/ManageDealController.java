package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.goflash.api.common.DeleteRequest;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Deal;
import com.goflash.api.entity.Media;
import com.goflash.api.service.DealService;
import com.goflash.api.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "商品管理")
@SaCheckPermission("deal.manage")
@RestController
@RequestMapping("/api/manage/shop/deals")
@RequiredArgsConstructor
public class ManageDealController {
    private final DealService dealService;
    private final MediaService mediaService;

    @Operation(summary = "商品分页查询")
    @GetMapping
    public PageResult<Deal> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String store,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Boolean isTop,
            @RequestParam(required = false) Boolean show,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String orderBy) {
        return dealService.paginate(page, limit, category, store, brand, isTop, show, search, source, orderBy);
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{item}")
    public Deal detail(@PathVariable("item") String item) {
        return dealService.detail(item);
    }

    @Operation(summary = "新增商品")
    @PostMapping
    public Deal store(@RequestBody Map<String, Object> body) {
        return dealService.create(body);
    }

    @Operation(summary = "更新商品")
    @PatchMapping
    public Deal update(@RequestBody Map<String, Object> body) {
        return dealService.update(body);
    }

    @Operation(summary = "批量删除商品")
    @DeleteMapping
    public Map<String, Object> delete(@RequestBody DeleteRequest req) {
        dealService.delete(req.getItems());
        return Map.of("result", true);
    }

    @Operation(summary = "上传商品图片")
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Media uploadImage(
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        return mediaService.upload(image != null ? image : file, StpUtil.getLoginIdAsString(), "deals");
    }
}
