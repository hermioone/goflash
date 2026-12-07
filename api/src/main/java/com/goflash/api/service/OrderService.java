package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Brand;
import com.goflash.api.entity.Deal;
import com.goflash.api.entity.Order;
import com.goflash.api.entity.Store;
import com.goflash.api.entity.User;
import com.goflash.api.mapper.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final BrandMapper brandMapper;
    private final DealMapper dealMapper;
    private final StoreMapper storeMapper;
    private final UserMapper userMapper;

    public PageResult<Order> paginate(long page, long limit, String userId, String storeId, String brandId) {
        LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<>();
        if (userId != null && !userId.isBlank()) qw.eq(Order::getUserId, userId);
        if (storeId != null && !storeId.isBlank()) qw.eq(Order::getStoreId, storeId);
        if (brandId != null && !brandId.isBlank()) qw.eq(Order::getBrandId, brandId);
        qw.orderByDesc(Order::getCreatedAt);
        Page<Order> p = orderMapper.selectPage(new Page<>(page, limit), qw);
        p.getRecords().forEach(this::hydrate);
        return PageResult.of(p, p.getRecords());
    }

    public ExportResult exportOrders(String startStr, String endStr) {
        LocalDateTime start = parseStart(startStr);
        LocalDateTime end = parseEnd(endStr);
        if (start != null && end != null && end.isBefore(start)) {
            throw ApiException.forbidden("Orders cannot be exported because start time cannot be after end time");
        }

        LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<>();
        if (start != null) qw.ge(Order::getCreatedAt, start);
        if (end != null) qw.le(Order::getCreatedAt, end);
        qw.orderByDesc(Order::getCreatedAt);

        List<Order> items = orderMapper.selectList(qw);
        items.forEach(this::hydrate);

        String sheetName = LocalDateTime.now().format(FILE_TS);
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet(sheetName);
            String[] headers = {"ID", "Numeric", "User", "Store", "Brand", "Date", "Order Price", "Status"};
            Row headRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headRow.createCell(i).setCellValue(headers[i]);
            }
            int rowIdx = 1;
            for (Order item : items) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(item.getId() != null ? item.getId() : "");
                row.createCell(1).setCellValue(item.getNumerical() != null ? item.getNumerical() : "");
                String userText = "";
                if (item.getUser() != null) {
                    userText = item.getUser().getUsername() + (item.getUser().getEmail() != null ? "/" + item.getUser().getEmail() : "");
                }
                row.createCell(2).setCellValue(userText);
                row.createCell(3).setCellValue(item.getStore() != null ? item.getStore().getName() : "");
                row.createCell(4).setCellValue(item.getBrand() != null ? item.getBrand().getName() : "");
                row.createCell(5).setCellValue(item.getCreatedAt() != null ? item.getCreatedAt().toString() : "");
                row.createCell(6).setCellValue(item.getAmount() != null ? item.getAmount() : 0);
                row.createCell(7).setCellValue(Boolean.TRUE.equals(item.getStatus()) ? "Reject" : "Pending");
            }
            wb.write(out);
            return new ExportResult(sheetName + ".xlsx", out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Failed to export orders to Excel", e);
        }
    }

    public Order hydrate(Order o) {
        if (o == null) return null;
        if (o.getBrandId() != null) o.setBrand(brandMapper.selectById(o.getBrandId()));
        if (o.getDealId() != null) o.setDeal(dealMapper.selectById(o.getDealId()));
        if (o.getStoreId() != null) o.setStore(storeMapper.selectById(o.getStoreId()));
        if (o.getUserId() != null) o.setUser(userMapper.selectById(o.getUserId()));
        return o;
    }

    private LocalDateTime parseStart(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s.substring(0, 10)).atStartOfDay();
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDateTime parseEnd(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s.substring(0, 10)).atTime(LocalTime.MAX);
        } catch (Exception e) {
            return null;
        }
    }

    public record ExportResult(String filename, byte[] bytes) {}
}
