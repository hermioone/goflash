package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.goflash.api.common.DeleteRequest;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Brand;
import com.goflash.api.entity.Media;
import com.goflash.api.service.BrandService;
import com.goflash.api.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "品牌管理")
@SaCheckPermission("brand.manage")
@RestController
@RequestMapping("/api/manage/shop/brands")
@RequiredArgsConstructor
public class ManageBrandController {
    private final BrandService brandService;
    private final MediaService mediaService;

    @Operation(summary = "品牌分页查询")
    @GetMapping
    public PageResult<Brand> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String search) {
        return brandService.paginate(page, limit, search);
    }

    @Operation(summary = "品牌详情")
    @GetMapping("/{item}")
    public Brand detail(@PathVariable("item") String item) {
        return brandService.detail(item);
    }

    @Operation(summary = "新增品牌")
    @PostMapping
    public Brand store(@RequestBody Map<String, Object> body) {
        return brandService.create(body);
    }

    @Operation(summary = "更新品牌")
    @PatchMapping
    public Brand update(@RequestBody Map<String, Object> body) {
        return brandService.update(body);
    }

    @Operation(summary = "批量删除品牌")
    @DeleteMapping
    public Map<String, Object> delete(@RequestBody DeleteRequest req) {
        brandService.delete(req.getItems());
        return Map.of("result", true);
    }

    @Operation(summary = "上传品牌Logo")
    @PostMapping(value = {"/logo", "/upload"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Media uploadLogo(
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        return mediaService.upload(image != null ? image : file, StpUtil.getLoginIdAsString(), "brands");
    }
}
