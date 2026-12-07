package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Store;
import com.goflash.api.mapper.MediaMapper;
import com.goflash.api.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StoreService {
    private final StoreMapper storeMapper;
    private final MediaMapper mediaMapper;

    public PageResult<Store> paginate(long page, long limit, String search) {
        LambdaQueryWrapper<Store> qw = new LambdaQueryWrapper<>();
        if (search != null && !search.isBlank()) {
            qw.like(Store::getName, search);
        }
        Page<Store> p = storeMapper.selectPage(new Page<>(page, limit), qw);
        p.getRecords().forEach(this::hydrate);
        return PageResult.of(p, p.getRecords());
    }

    public Store detail(String id) {
        Store s = storeMapper.selectById(id);
        if (s == null) throw ApiException.notFound("Store not found");
        return hydrate(s);
    }

    public Store create(Map<String, Object> body) {
        Store s = new Store();
        s.setId(UUID.randomUUID().toString());
        s.setName(str(body.get("name"), ""));
        s.setScript(str(body.get("script"), ""));
        s.setCashbackSetting(num(body.get("cashbackSetting"), 0));
        s.setCountry(str(body.get("country"), "US"));
        s.setAllianceName(str(body.get("allianceName"), s.getName()));
        s.setUrl(str(body.get("url"), s.getScript()));
        s.setLogoId(str(body.get("logo"), null));
        s.setBackgroundId(str(body.get("background"), null));
        storeMapper.insert(s);
        return hydrate(s);
    }

    public Store update(Map<String, Object> body) {
        String id = str(body.get("id"), null);
        if (id == null) throw ApiException.badRequest("id is required");
        Store s = storeMapper.selectById(id);
        if (s == null) throw ApiException.notFound("Store not found");
        if (body.containsKey("name") && body.get("name") != null) s.setName(str(body.get("name"), s.getName()));
        if (body.containsKey("script") && body.get("script") != null) s.setScript(str(body.get("script"), s.getScript()));
        if (body.containsKey("cashbackSetting") && body.get("cashbackSetting") != null) {
            s.setCashbackSetting(num(body.get("cashbackSetting"), s.getCashbackSetting()));
        }
        if (body.containsKey("country") && body.get("country") != null) s.setCountry(str(body.get("country"), s.getCountry()));
        if (body.containsKey("allianceName") && body.get("allianceName") != null) s.setAllianceName(str(body.get("allianceName"), s.getAllianceName()));
        if (body.containsKey("url") && body.get("url") != null) s.setUrl(str(body.get("url"), s.getUrl()));
        if (body.containsKey("logo")) s.setLogoId(str(body.get("logo"), null));
        if (body.containsKey("background")) s.setBackgroundId(str(body.get("background"), null));
        storeMapper.updateById(s);
        return hydrate(s);
    }

    public void delete(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        storeMapper.deleteBatchIds(ids);
    }

    public Store hydrate(Store s) {
        if (s == null) return null;
        if (s.getLogoId() != null) s.setLogo(mediaMapper.selectById(s.getLogoId()));
        if (s.getBackgroundId() != null) s.setBackground(mediaMapper.selectById(s.getBackgroundId()));
        return s;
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
}
