package com.goflash.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.goflash.api.common.PageResult;
import com.goflash.api.entity.Order;
import com.goflash.api.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "订单管理")
@SaCheckPermission("order.manage")
@RestController
@RequestMapping("/api/manage/shop/orders")
@RequiredArgsConstructor
public class ManageOrderController {
    private final OrderService orderService;

    @Operation(summary = "订单分页查询")
    @GetMapping
    public PageResult<Order> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(required = false) String user,
            @RequestParam(required = false) String store,
            @RequestParam(required = false) String brand) {
        return orderService.paginate(page, limit, user, store, brand);
    }

    @Operation(summary = "同步联盟订单")
    @PostMapping("/sync")
    public boolean sync() {
        return true;
    }

    @Operation(summary = "导出订单 Excel")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportOrder(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        OrderService.ExportResult result = orderService.exportOrders(start, end);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(ContentDisposition.attachment().filename(result.filename()).build());
        return ResponseEntity.ok().headers(headers).body(result.bytes());
    }
}
