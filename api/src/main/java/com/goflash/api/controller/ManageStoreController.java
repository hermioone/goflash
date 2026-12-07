package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.goflash.api.common.DeleteRequest;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Media;
import com.goflash.api.entity.Store;
import com.goflash.api.service.MediaService;
import com.goflash.api.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "联盟管理")
@SaCheckPermission("store.manage")
@RestController
@RequestMapping("/api/manage/shop/stores")
@RequiredArgsConstructor
public class ManageStoreController {
    private final StoreService storeService;
    private final MediaService mediaService;

    @Operation(summary = "联盟商家分页查询")
    @GetMapping
    public PageResult<Store> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String search) {
        return storeService.paginate(page, limit, search);
    }

    @Operation(summary = "联盟商家详情")
    @GetMapping("/{item}")
    public Store detail(@PathVariable("item") String item) {
        return storeService.detail(item);
    }

    @Operation(summary = "新增联盟商家")
    @PostMapping
    public Store store(@RequestBody Map<String, Object> body) {
        return storeService.create(body);
    }

    @Operation(summary = "更新联盟商家")
    @PatchMapping
    public Store update(@RequestBody Map<String, Object> body) {
        return storeService.update(body);
    }

    @Operation(summary = "批量删除联盟商家")
    @DeleteMapping
    public Map<String, Object> delete(@RequestBody DeleteRequest req) {
        storeService.delete(req.getItems());
        return Map.of("result", true);
    }

    @Operation(summary = "上传联盟商家Logo")
    @PostMapping(value = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Media uploadLogo(
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        return mediaService.upload(image != null ? image : file, StpUtil.getLoginIdAsString(), "stores");
    }
}
