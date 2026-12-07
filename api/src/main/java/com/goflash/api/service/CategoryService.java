package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Category;
import com.goflash.api.entity.DealCategory;
import com.goflash.api.mapper.CategoryMapper;
import com.goflash.api.mapper.DealCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryMapper categoryMapper;
    private final DealCategoryMapper dealCategoryMapper;

    public List<Category> listAll() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getCustomOrder));
    }

    public PageResult<Category> paginate(long page, long limit, String search) {
        LambdaQueryWrapper<Category> qw = new LambdaQueryWrapper<>();
        if (search != null && !search.isBlank()) {
            qw.like(Category::getName, search);
        }
        qw.orderByAsc(Category::getCustomOrder);
        Page<Category> p = categoryMapper.selectPage(new Page<>(page, limit), qw);
        return PageResult.of(p, p.getRecords());
    }

    public Category detail(String id) {
        Category c = categoryMapper.selectById(id);
        if (c == null) throw ApiException.notFound("Category not found");
        return c;
    }

    public Category create(Map<String, Object> body) {
        Category c = new Category();
        c.setId(UUID.randomUUID().toString());
        c.setName(String.valueOf(body.getOrDefault("name", "")));
        if (body.get("icon") != null) c.setIcon(String.valueOf(body.get("icon")));
        c.setCustomOrder(body.get("customOrder") instanceof Number n ? n.intValue() : 0);
        categoryMapper.insert(c);
        return c;
    }

    public Category update(Map<String, Object> body) {
        String id = body.get("id") != null ? String.valueOf(body.get("id")) : null;
        if (id == null) throw ApiException.badRequest("id is required");
        Category c = detail(id);
        if (body.containsKey("name") && body.get("name") != null) c.setName(String.valueOf(body.get("name")));
        if (body.containsKey("icon")) c.setIcon(body.get("icon") != null ? String.valueOf(body.get("icon")) : null);
        if (body.get("customOrder") instanceof Number n) c.setCustomOrder(n.intValue());
        categoryMapper.updateById(c);
        return c;
    }

    public void delete(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        dealCategoryMapper.delete(new LambdaQueryWrapper<DealCategory>().in(DealCategory::getCategoryId, ids));
        categoryMapper.deleteBatchIds(ids);
    }
}
