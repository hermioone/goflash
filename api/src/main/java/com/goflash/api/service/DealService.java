package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.*;
import com.goflash.api.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DealService {
    private final DealMapper dealMapper;
    private final MediaMapper mediaMapper;
    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;
    private final StoreMapper storeMapper;
    private final DealCategoryMapper dealCategoryMapper;
    private final DealFavoriteMapper dealFavoriteMapper;
    private final PushedMapper pushedMapper;
    private final UserMapper userMapper;
    private final BrandService brandService;
    private final StoreService storeService;

    public PageResult<Deal> paginate(long page, long limit, String categoryId, String storeId, String brandId,
                                     Boolean isTop, Boolean show, String search, String source, String orderBy) {
        LambdaQueryWrapper<Deal> qw = new LambdaQueryWrapper<>();
        if (show != null) qw.eq(Deal::getShow, show);
        if (storeId != null && !storeId.isBlank()) qw.eq(Deal::getStoreId, storeId);
        if (brandId != null && !brandId.isBlank()) qw.eq(Deal::getBrandId, brandId);
        if (isTop != null) qw.eq(Deal::getIsTop, isTop);
        if (source != null && !source.isBlank()) qw.like(Deal::getSource, source);

        if (categoryId != null && !categoryId.isBlank()) {
            List<String> dealIds = dealCategoryMapper.selectList(
                            new LambdaQueryWrapper<DealCategory>().eq(DealCategory::getCategoryId, categoryId))
                    .stream().map(DealCategory::getDealId).toList();
            if (dealIds.isEmpty()) return PageResult.of(List.of(), 0, page, limit);
            qw.in(Deal::getId, dealIds);
        }

        if (search != null && !search.isBlank()) {
            qw.and(w -> w.like(Deal::getTitle, search)
                    .or().like(Deal::getDescription, search)
                    .or().like(Deal::getKeywordsRaw, search));
        }

        if ("custom".equalsIgnoreCase(orderBy)) {
            qw.orderByAsc(Deal::getCustomOrder).orderByDesc(Deal::getCreatedAt);
        } else if ("updatedAt".equalsIgnoreCase(orderBy)) {
            qw.orderByDesc(Deal::getUpdatedAt);
        } else {
            qw.orderByDesc(Deal::getCreatedAt);
        }

        Page<Deal> p = dealMapper.selectPage(new Page<>(page, limit), qw);
        p.getRecords().forEach(this::hydrate);
        return PageResult.of(p, p.getRecords());
    }

    public Deal detail(String id) {
        Deal d = dealMapper.selectById(id);
        if (d == null) throw ApiException.notFound("Deal not found");
        return hydrate(d);
    }

    @Transactional
    public Deal create(Map<String, Object> body) {
        Deal d = new Deal();
        d.setId(UUID.randomUUID().toString());
        d.setTitle(str(body.get("title"), ""));
        d.setDescription(str(body.get("description"), ""));
        d.setPrice(num(body.get("price"), 0));
        if (body.get("oldPrice") != null) d.setOldPrice(num(body.get("oldPrice"), 0));
        d.setLink(str(body.get("link"), ""));
        d.setIsTop(bool(body.get("isTop"), false));
        d.setEndedAt(str(body.get("endedAt"), null));
        d.setSource(str(body.get("source"), "manual"));
        d.setShow(bool(body.get("show"), true));
        d.setCustomOrder((int) num(body.get("customOrder"), 0));
        d.setBrandId(str(body.get("brand"), null));
        d.setStoreId(str(body.get("store"), null));
        if (body.get("keywords") instanceof List<?> kws) {
            d.setKeywords(kws.stream().map(String::valueOf).toList());
        }
        d.setCreatedAt(LocalDateTime.now());
        d.setUpdatedAt(LocalDateTime.now());
        dealMapper.insert(d);

        bindImage(d.getId(), body.get("image"));
        replaceCategories(d.getId(), asStringList(body.get("categories")));
        return hydrate(d);
    }

    @Transactional
    public Deal update(Map<String, Object> body) {
        String id = str(body.get("id"), null);
        if (id == null) throw ApiException.badRequest("id is required");
        Deal d = dealMapper.selectById(id);
        if (d == null) throw ApiException.notFound("Deal not found");

        if (body.containsKey("title") && body.get("title") != null) d.setTitle(str(body.get("title"), d.getTitle()));
        if (body.containsKey("description") && body.get("description") != null) d.setDescription(str(body.get("description"), d.getDescription()));
        if (body.containsKey("price") && body.get("price") != null) d.setPrice(num(body.get("price"), d.getPrice()));
        if (body.containsKey("oldPrice") && body.get("oldPrice") != null) d.setOldPrice(num(body.get("oldPrice"), 0));
        if (body.containsKey("link") && body.get("link") != null) d.setLink(str(body.get("link"), d.getLink()));
        if (body.containsKey("isTop") && body.get("isTop") != null) d.setIsTop(bool(body.get("isTop"), d.getIsTop()));
        if (body.containsKey("endedAt")) d.setEndedAt(str(body.get("endedAt"), null));
        if (body.containsKey("source") && body.get("source") != null) d.setSource(str(body.get("source"), d.getSource()));
        if (body.containsKey("show") && body.get("show") != null) d.setShow(bool(body.get("show"), d.getShow()));
        if (body.containsKey("customOrder") && body.get("customOrder") != null) d.setCustomOrder((int) num(body.get("customOrder"), d.getCustomOrder()));
        if (body.containsKey("brand") && body.get("brand") != null) d.setBrandId(str(body.get("brand"), d.getBrandId()));
        if (body.containsKey("store") && body.get("store") != null) d.setStoreId(str(body.get("store"), d.getStoreId()));
        if (body.get("keywords") instanceof List<?> kws) {
            d.setKeywords(kws.stream().map(String::valueOf).toList());
        }
        d.setUpdatedAt(LocalDateTime.now());
        dealMapper.updateById(d);

        if (body.get("image") != null) bindImage(d.getId(), body.get("image"));
        if (body.containsKey("categories")) replaceCategories(d.getId(), asStringList(body.get("categories")));
        return hydrate(d);
    }

    @Transactional
    public void delete(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        dealCategoryMapper.delete(new LambdaQueryWrapper<DealCategory>().in(DealCategory::getDealId, ids));
        dealFavoriteMapper.delete(new LambdaQueryWrapper<DealFavorite>().in(DealFavorite::getDealId, ids));
        pushedMapper.delete(new LambdaQueryWrapper<Pushed>().in(Pushed::getDealId, ids));
        dealMapper.deleteBatchIds(ids);
    }

    @Transactional
    public Deal favorite(String dealId, String userId, boolean cancelOnly) {
        Deal d = dealMapper.selectById(dealId);
        if (d == null) throw ApiException.notFound("Deal not found");
        LambdaQueryWrapper<DealFavorite> qw = new LambdaQueryWrapper<DealFavorite>()
                .eq(DealFavorite::getDealId, dealId)
                .eq(DealFavorite::getUserId, userId);
        Long cnt = dealFavoriteMapper.selectCount(qw);
        if (cnt > 0) {
            dealFavoriteMapper.delete(qw);
        } else if (!cancelOnly) {
            dealFavoriteMapper.insert(new DealFavorite(dealId, userId));
        }
        return hydrate(d);
    }

    public List<Pushed> getPushed() {
        List<Pushed> list = pushedMapper.selectList(new LambdaQueryWrapper<Pushed>().last("LIMIT 5"));
        for (Pushed p : list) {
            Deal d = dealMapper.selectById(p.getDealId());
            if (d != null) p.setDeal(hydrate(d));
        }
        return list;
    }

    public Deal hydrate(Deal d) {
        if (d == null) return null;
        d.setImage(mediaMapper.selectOne(new LambdaQueryWrapper<Media>()
                .eq(Media::getDealId, d.getId()).last("LIMIT 1")));
        if (d.getBrandId() != null) {
            Brand b = brandMapper.selectById(d.getBrandId());
            d.setBrand(brandService.hydrate(b));
        }
        if (d.getStoreId() != null) {
            Store s = storeMapper.selectById(d.getStoreId());
            d.setStore(storeService.hydrate(s));
        }
        List<String> catIds = dealCategoryMapper.selectList(
                        new LambdaQueryWrapper<DealCategory>().eq(DealCategory::getDealId, d.getId()))
                .stream().map(DealCategory::getCategoryId).toList();
        d.setCategories(catIds.isEmpty() ? List.of() : categoryMapper.selectBatchIds(catIds));

        List<String> favUserIds = dealFavoriteMapper.selectList(
                        new LambdaQueryWrapper<DealFavorite>().eq(DealFavorite::getDealId, d.getId()))
                .stream().map(DealFavorite::getUserId).toList();
        d.setFavoriters(favUserIds.isEmpty() ? List.of() : userMapper.selectBatchIds(favUserIds));

        d.setPushed(pushedMapper.selectOne(new LambdaQueryWrapper<Pushed>()
                .eq(Pushed::getDealId, d.getId()).last("LIMIT 1")));
        return d;
    }

    private void bindImage(String dealId, Object imageObj) {
        if (imageObj == null) return;
        String mediaId = String.valueOf(imageObj);
        if (mediaId.isBlank()) return;
        Media old = mediaMapper.selectOne(new LambdaQueryWrapper<Media>().eq(Media::getDealId, dealId));
        if (old != null && !old.getId().equals(mediaId)) {
            old.setDealId(null);
            mediaMapper.updateById(old);
        }
        Media m = mediaMapper.selectById(mediaId);
        if (m != null) {
            m.setDealId(dealId);
            mediaMapper.updateById(m);
        }
    }

    private void replaceCategories(String dealId, List<String> catIds) {
        dealCategoryMapper.delete(new LambdaQueryWrapper<DealCategory>().eq(DealCategory::getDealId, dealId));
        if (catIds != null) {
            for (String cid : catIds) {
                dealCategoryMapper.insert(new DealCategory(dealId, cid));
            }
        }
    }

    private String str(Object o, String def) {
        return o == null ? def : String.valueOf(o);
    }

    private double num(Object o, double def) {
        if (o instanceof Number n) return n.doubleValue();
        try {
            return o != null ? Double.parseDouble(o.toString()) : def;
        } catch (Exception e) {
            return def;
        }
    }

    private boolean bool(Object o, boolean def) {
        if (o instanceof Boolean b) return b;
        if (o != null) return Boolean.parseBoolean(o.toString());
        return def;
    }

    private List<String> asStringList(Object o) {
        if (o instanceof List<?> list) return list.stream().map(String::valueOf).toList();
        return List.of();
    }
}
