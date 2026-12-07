package com.goflash.api.controller;

import com.goflash.api.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "文件操作", description = "浏览与下载媒体图片")
@RestController
@RequestMapping("/api/medias")
@RequiredArgsConstructor
public class MediaController {
    private final MediaService mediaService;

    @Operation(summary = "获取图片")
    @GetMapping("/images/{id}.{ext}")
    public ResponseEntity<Resource> image(@PathVariable("id") String id, @PathVariable("ext") String ext) {
        return mediaService.loadImage(id, "." + ext);
    }
}
