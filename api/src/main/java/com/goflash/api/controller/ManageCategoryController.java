package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.goflash.api.common.DeleteRequest;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Category;
import com.goflash.api.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "分类管理")
@SaCheckPermission("category.manage")
@RestController
@RequestMapping("/api/manage/shop/categories")
@RequiredArgsConstructor
public class ManageCategoryController {
    private final CategoryService categoryService;

    @Operation(summary = "分类分页查询")
    @GetMapping
    public PageResult<Category> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String search) {
        return categoryService.paginate(page, limit, search);
    }

    @Operation(summary = "分类详情")
    @GetMapping("/{item}")
    public Category detail(@PathVariable("item") String item) {
        return categoryService.detail(item);
    }

    @Operation(summary = "新增分类")
    @PostMapping
    public Category store(@RequestBody Map<String, Object> body) {
        return categoryService.create(body);
    }

    @Operation(summary = "更新分类")
    @PatchMapping
    public Category update(@RequestBody Map<String, Object> body) {
        return categoryService.update(body);
    }

    @Operation(summary = "批量删除分类")
    @DeleteMapping
    public Map<String, Object> delete(@RequestBody DeleteRequest req) {
        categoryService.delete(req.getItems());
        return Map.of("result", true);
    }
}
