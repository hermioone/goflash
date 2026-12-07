package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Banner;
import com.goflash.api.entity.Media;
import com.goflash.api.mapper.BannerMapper;
import com.goflash.api.mapper.MediaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BannerService {
    private final BannerMapper bannerMapper;
    private final MediaMapper mediaMapper;
    private final StoreService storeService;

    public PageResult<Banner> paginate(long page, long limit) {
        Page<Banner> p = bannerMapper.selectPage(new Page<>(page, limit),
                new LambdaQueryWrapper<Banner>()
                        .orderByAsc(Banner::getCustomOrder)
                        .orderByDesc(Banner::getCreatedAt));
        p.getRecords().forEach(this::hydrate);
        return PageResult.of(p, p.getRecords());
    }

    public Banner detail(String id) {
        Banner b = bannerMapper.selectById(id);
        if (b == null) throw ApiException.notFound("Banner not found");
        return hydrate(b);
    }

    @Transactional
    public Banner create(Map<String, Object> body) {
        Banner b = new Banner();
        b.setId(UUID.randomUUID().toString());
        b.setName(String.valueOf(body.getOrDefault("name", "")));
        b.setLink(String.valueOf(body.getOrDefault("link", "")));
        b.setDiscountInfo(String.valueOf(body.getOrDefault("discountInfo", "")));
        b.setStoreId(body.get("store") != null ? String.valueOf(body.get("store")) : null);
        b.setCustomOrder(body.get("customOrder") instanceof Number n ? n.intValue() : 0);
        b.setCreatedAt(LocalDateTime.now());
        b.setUpdatedAt(LocalDateTime.now());
        bannerMapper.insert(b);
        bindImage(b.getId(), body.get("image"));
        return hydrate(b);
    }

    @Transactional
    public Banner update(Map<String, Object> body) {
        String id = body.get("id") != null ? String.valueOf(body.get("id")) : null;
        if (id == null) throw ApiException.badRequest("id is required");
        Banner b = bannerMapper.selectById(id);
        if (b == null) throw ApiException.notFound("Banner not found");
        if (body.get("name") != null) b.setName(String.valueOf(body.get("name")));
        if (body.get("link") != null) b.setLink(String.valueOf(body.get("link")));
        if (body.get("discountInfo") != null) b.setDiscountInfo(String.valueOf(body.get("discountInfo")));
        if (body.containsKey("store")) b.setStoreId(body.get("store") != null ? String.valueOf(body.get("store")) : null);
        if (body.get("customOrder") instanceof Number n) b.setCustomOrder(n.intValue());
        b.setUpdatedAt(LocalDateTime.now());
        bannerMapper.updateById(b);
        if (body.get("image") != null) {
            bindImage(b.getId(), body.get("image"));
        }
        return hydrate(b);
    }

    public void delete(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        bannerMapper.deleteBatchIds(ids);
    }

    public Banner hydrate(Banner b) {
        if (b == null) return null;
        b.setImage(mediaMapper.selectOne(new LambdaQueryWrapper<Media>()
                .eq(Media::getBannerId, b.getId()).last("LIMIT 1")));
        if (b.getStoreId() != null) {
            try {
                b.setStore(storeService.detail(b.getStoreId()));
            } catch (Exception ignored) {
            }
        }
        return b;
    }

    private void bindImage(String bannerId, Object imageObj) {
        if (imageObj == null) return;
        String mediaId = String.valueOf(imageObj);
        if (mediaId.isBlank()) return;
        Media old = mediaMapper.selectOne(new LambdaQueryWrapper<Media>().eq(Media::getBannerId, bannerId));
        if (old != null && !old.getId().equals(mediaId)) {
            old.setBannerId(null);
            mediaMapper.updateById(old);
        }
        Media m = mediaMapper.selectById(mediaId);
        if (m != null) {
            m.setBannerId(bannerId);
            mediaMapper.updateById(m);
        }
    }
}
