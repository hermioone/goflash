package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.goflash.api.common.DeleteRequest;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Banner;
import com.goflash.api.entity.Media;
import com.goflash.api.service.BannerService;
import com.goflash.api.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "Banner管理")
@SaCheckPermission("banner.manage")
@RestController
@RequestMapping({"/api/manage/banner", "/api/manage/shop/banner"})
@RequiredArgsConstructor
public class ManageBannerController {
    private final BannerService bannerService;
    private final MediaService mediaService;

    @Operation(summary = "Banner分页查询")
    @GetMapping
    public PageResult<Banner> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit) {
        return bannerService.paginate(page, limit);
    }

    @Operation(summary = "Banner详情")
    @GetMapping("/{item}")
    public Banner detail(@PathVariable("item") String item) {
        return bannerService.detail(item);
    }

    @Operation(summary = "新增Banner")
    @PostMapping
    public Banner store(@RequestBody Map<String, Object> body) {
        return bannerService.create(body);
    }

    @Operation(summary = "更新Banner")
    @PatchMapping
    public Banner update(@RequestBody Map<String, Object> body) {
        return bannerService.update(body);
    }

    @Operation(summary = "批量删除Banner")
    @DeleteMapping
    public Map<String, Object> delete(@RequestBody DeleteRequest req) {
        bannerService.delete(req.getItems());
        return Map.of("result", true);
    }

    @Operation(summary = "上传Banner图片")
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Media uploadImage(
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        return mediaService.upload(image != null ? image : file, StpUtil.getLoginIdAsString(), "banners");
    }
}
