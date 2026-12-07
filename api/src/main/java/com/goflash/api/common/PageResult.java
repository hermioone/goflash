package com.goflash.api.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private List<T> items;
    private Meta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Meta {
        private long totalItems;
        private int itemCount;
        private long itemsPerPage;
        private long totalPages;
        private long currentPage;
    }

    public static <T> PageResult<T> of(IPage<?> page, List<T> items) {
        long total = page.getTotal();
        long size = page.getSize();
        long pages = size > 0 ? (long) Math.ceil((double) total / size) : 0;
        return PageResult.<T>builder()
                .items(items)
                .meta(Meta.builder()
                        .totalItems(total)
                        .itemCount(items.size())
                        .itemsPerPage(size)
                        .totalPages(pages)
                        .currentPage(page.getCurrent())
                        .build())
                .build();
    }

    public static <T> PageResult<T> of(List<T> items, long total, long page, long limit) {
        long pages = limit > 0 ? (long) Math.ceil((double) total / limit) : 0;
        return PageResult.<T>builder()
                .items(items)
                .meta(Meta.builder()
                        .totalItems(total)
                        .itemCount(items.size())
                        .itemsPerPage(limit)
                        .totalPages(pages)
                        .currentPage(page)
                        .build())
                .build();
    }
}
