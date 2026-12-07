package com.goflash.api.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.goflash.api.config.AppProperties;
import com.goflash.api.entity.SysConfig;
import com.goflash.api.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CouponService {
    private static final String COUPON_KEY = "coupon";

    private final SysConfigMapper sysConfigMapper;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;

    public Map<String, Object> getConfig() {
        SysConfig cfg = sysConfigMapper.selectById(COUPON_KEY);
        if (cfg != null && cfg.getConfigValue() != null) {
            try {
                return objectMapper.readValue(cfg.getConfigValue(), new TypeReference<>() {});
            } catch (Exception ignored) {
            }
        }
        Map<String, Object> defaults = new LinkedHashMap<>();
        defaults.put("value", appProperties.getCoupon().getValue());
        defaults.put("register", appProperties.getCoupon().getRegister());
        defaults.put("consume", appProperties.getCoupon().getConsume());
        return defaults;
    }

    public Map<String, Object> updateConfig(Map<String, Object> patch) {
        Map<String, Object> merged = new LinkedHashMap<>(getConfig());
        if (patch != null) {
            if (patch.containsKey("value") && patch.get("value") != null) merged.put("value", patch.get("value"));
            if (patch.containsKey("register") && patch.get("register") != null) merged.put("register", patch.get("register"));
            if (patch.containsKey("consume") && patch.get("consume") != null) merged.put("consume", patch.get("consume"));
        }
        try {
            String json = objectMapper.writeValueAsString(merged);
            SysConfig existing = sysConfigMapper.selectById(COUPON_KEY);
            if (existing == null) {
                sysConfigMapper.insert(new SysConfig(COUPON_KEY, json, LocalDateTime.now()));
            } else {
                existing.setConfigValue(json);
                existing.setUpdatedAt(LocalDateTime.now());
                sysConfigMapper.updateById(existing);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to save coupon config", e);
        }
        return merged;
    }

    public double getDouble(String key, double fallback) {
        Object val = getConfig().get(key);
        if (val instanceof Number n) return n.doubleValue();
        try {
            return val != null ? Double.parseDouble(val.toString()) : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }
}
