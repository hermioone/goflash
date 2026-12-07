package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Brand;
import com.goflash.api.entity.Media;
import com.goflash.api.mapper.BrandMapper;
import com.goflash.api.mapper.MediaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BrandService {
    private final BrandMapper brandMapper;
    private final MediaMapper mediaMapper;

    public PageResult<Brand> paginate(long page, long limit, String search) {
        LambdaQueryWrapper<Brand> qw = new LambdaQueryWrapper<>();
        if (search != null && !search.isBlank()) {
            qw.like(Brand::getName, search);
        }
        Page<Brand> p = brandMapper.selectPage(new Page<>(page, limit), qw);
        p.getRecords().forEach(this::hydrate);
        return PageResult.of(p, p.getRecords());
    }

    public Brand detail(String id) {
        Brand b = brandMapper.selectById(id);
        if (b == null) throw ApiException.notFound("Brand not found");
        return hydrate(b);
    }

    @Transactional
    public Brand create(Map<String, Object> body) {
        Brand b = new Brand();
        b.setId(UUID.randomUUID().toString());
        b.setName(String.valueOf(body.getOrDefault("name", "")));
        brandMapper.insert(b);
        bindLogo(b.getId(), body.get("logo"));
        return hydrate(b);
    }

    @Transactional
    public Brand update(Map<String, Object> body) {
        String id = body.get("id") != null ? String.valueOf(body.get("id")) : null;
        if (id == null) throw ApiException.badRequest("id is required");
        Brand b = brandMapper.selectById(id);
        if (b == null) throw ApiException.notFound("Brand not found");
        if (body.get("name") != null) b.setName(String.valueOf(body.get("name")));
        brandMapper.updateById(b);
        if (body.containsKey("logo") && body.get("logo") != null) {
            bindLogo(b.getId(), body.get("logo"));
        }
        return hydrate(b);
    }

    public void delete(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        brandMapper.deleteBatchIds(ids);
    }

    public Brand hydrate(Brand b) {
        if (b == null) return null;
        b.setLogo(mediaMapper.selectOne(new LambdaQueryWrapper<Media>()
                .eq(Media::getBrandId, b.getId()).last("LIMIT 1")));
        return b;
    }

    private void bindLogo(String brandId, Object logoObj) {
        if (logoObj == null) return;
        String mediaId = String.valueOf(logoObj);
        if (mediaId.isBlank()) return;
        Media old = mediaMapper.selectOne(new LambdaQueryWrapper<Media>().eq(Media::getBrandId, brandId));
        if (old != null && !old.getId().equals(mediaId)) {
            old.setBrandId(null);
            mediaMapper.updateById(old);
        }
        Media m = mediaMapper.selectById(mediaId);
        if (m != null) {
            m.setBrandId(brandId);
            mediaMapper.updateById(m);
        }
    }
}
