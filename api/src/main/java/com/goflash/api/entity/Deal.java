package com.goflash.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
@TableName("shop_deals")
public class Deal {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String title;
    private String description;
    @TableField("oldPrice")
    private Double oldPrice;
    private Double price;
    private String link;
    @TableField("isTop")
    private Boolean isTop;
    @TableField("endedAt")
    private String endedAt;
    private String source;
    @TableField("`show`")
    private Boolean show;
    @JsonIgnore
    @TableField("keywords")
    private String keywordsRaw;
    @TableField("customOrder")
    private Integer customOrder;
    @JsonIgnore
    @TableField("brandId")
    private String brandId;
    @JsonIgnore
    @TableField("storeId")
    private String storeId;
    @TableField("createdAt")
    private LocalDateTime createdAt;
    @TableField("updatedAt")
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private Media image;
    @TableField(exist = false)
    private List<Category> categories = new ArrayList<>();
    @TableField(exist = false)
    private Brand brand;
    @TableField(exist = false)
    private Store store;
    @TableField(exist = false)
    private List<User> favoriters = new ArrayList<>();
    @TableField(exist = false)
    private Pushed pushed;

    @JsonProperty("keywords")
    public List<String> getKeywords() {
        if (keywordsRaw == null || keywordsRaw.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.stream(keywordsRaw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public void setKeywords(List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) {
            this.keywordsRaw = null;
        } else {
            this.keywordsRaw = String.join(",", keywords);
        }
    }

    @JsonProperty("isExpired")
    public boolean isExpired() {
        if (endedAt == null || endedAt.isBlank()) {
            return false;
        }
        try {
            return Instant.parse(endedAt).isBefore(Instant.now());
        } catch (Exception ignored) {
            try {
                LocalDateTime dt = LocalDateTime.parse(endedAt.replace(" ", "T"));
                return dt.toInstant(ZoneOffset.UTC).isBefore(Instant.now());
            } catch (Exception e) {
                return false;
            }
        }
    }
}
