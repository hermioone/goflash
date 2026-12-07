package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.goflash.api.common.DeleteRequest;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Media;
import com.goflash.api.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "文件管理")
@SaCheckPermission("media.manage")
@RestController
@RequestMapping("/api/manage/medias")
@RequiredArgsConstructor
public class ManageMediaController {
    private final MediaService mediaService;

    @Operation(summary = "文件分页查询")
    @GetMapping
    public PageResult<Media> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit) {
        return mediaService.paginate(page, limit);
    }

    @Operation(summary = "文件详情")
    @GetMapping("/{item}")
    public Media detail(@PathVariable("item") String item) {
        return mediaService.detail(item);
    }

    @Operation(summary = "批量删除文件")
    @DeleteMapping
    public Map<String, Object> delete(@RequestBody DeleteRequest req) {
        mediaService.delete(req.getItems());
        return Map.of("result", true);
    }
}
