package com.flashcampus.order.controller;

import com.flashcampus.common.result.PageResult;
import com.flashcampus.common.result.R;
import com.flashcampus.model.dto.OrderCreateDTO;
import com.flashcampus.model.vo.OrderVO;
import com.flashcampus.order.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;

/**
 * 订单控制器
 */
@Api(tags = "订单管理")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @ApiOperation("创建订单")
    @PostMapping("/create")
    public R<OrderVO> createOrder(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody OrderCreateDTO dto) {
        return R.ok(orderService.createOrder(userId, dto));
    }

    @ApiOperation("计算配送费")
    @PostMapping("/calculate-fee")
    public R<BigDecimal> calculateDeliveryFee(
            @RequestParam BigDecimal pickupLat,
            @RequestParam BigDecimal pickupLng,
            @RequestParam BigDecimal deliveryLat,
            @RequestParam BigDecimal deliveryLng,
            @RequestParam(required = false) BigDecimal weight,
            @RequestParam(required = false) Integer deliveryType) {
        return R.ok(orderService.calculateDeliveryFee(pickupLat, pickupLng, deliveryLat, deliveryLng, weight, deliveryType));
    }

    @ApiOperation("获取订单列表")
    @GetMapping("/list")
    public R<PageResult<OrderVO>> getOrderList(
            @RequestHeader("X-User-Id") Long userId,
            @ApiParam("订单状态") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        return R.ok(orderService.getOrderList(userId, status, page, size));
    }

    @ApiOperation("获取订单详情")
    @GetMapping("/{id}")
    public R<OrderVO> getOrderDetail(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return R.ok(orderService.getOrderDetail(userId, id));
    }

    @ApiOperation("取消订单")
    @PutMapping("/cancel/{id}")
    public R<Void> cancelOrder(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        orderService.cancelOrder(userId, id, reason);
        return R.ok();
    }

    @ApiOperation("确认收货")
    @PutMapping("/confirm/{id}")
    public R<Void> confirmOrder(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        orderService.confirmOrder(userId, id);
        return R.ok();
    }

    @ApiOperation("评价订单")
    @PostMapping("/evaluate/{id}")
    public R<Void> evaluateOrder(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @RequestParam Integer rating,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String tags) {
        orderService.evaluateOrder(userId, id, rating, content, tags);
        return R.ok();
    }

    @ApiOperation("骑手接单")
    @PostMapping("/accept/{id}")
    public R<Void> acceptOrder(@RequestHeader("X-User-Id") Long riderId, @PathVariable Long id) {
        orderService.acceptOrder(riderId, id);
        return R.ok();
    }

    @ApiOperation("骑手取货")
    @PostMapping("/pickup/{id}")
    public R<Void> pickupOrder(@RequestHeader("X-User-Id") Long riderId, @PathVariable Long id) {
        orderService.pickupOrder(riderId, id);
        return R.ok();
    }

    @ApiOperation("骑手送达")
    @PostMapping("/deliver/{id}")
    public R<Void> deliverOrder(@RequestHeader("X-User-Id") Long riderId, @PathVariable Long id) {
        orderService.deliverOrder(riderId, id);
        return R.ok();
    }

    @ApiOperation("获取待接单订单")
    @GetMapping("/available")
    public R<PageResult<OrderVO>> getAvailableOrders(
            @RequestHeader("X-User-Id") Long riderId,
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        return R.ok(orderService.getAvailableOrders(riderId, page, size));
    }

    @ApiOperation("获取骑手订单")
    @GetMapping("/rider/mine")
    public R<PageResult<OrderVO>> getRiderOrders(
            @RequestHeader("X-User-Id") Long riderId,
            @ApiParam("订单状态") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        return R.ok(orderService.getRiderOrders(riderId, status, page, size));
    }

    @ApiOperation("获取订单列表（管理员）")
    @GetMapping("/admin/list")
    public R<PageResult<OrderVO>> getOrderListAdmin(
            @ApiParam("关键字") @RequestParam(required = false) String keyword,
            @ApiParam("订单状态") @RequestParam(required = false) Integer status,
            @ApiParam("配送类型") @RequestParam(required = false) Integer deliveryType,
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        return R.ok(orderService.getOrderListAdmin(keyword, status, deliveryType, page, size));
    }

    @ApiOperation("获取订单详情（管理员）")
    @GetMapping("/admin/{id}")
    public R<OrderVO> getOrderDetailAdmin(@PathVariable Long id) {
        return R.ok(orderService.getOrderDetailAdmin(id));
    }

    @ApiOperation("更新订单状态（管理员）")
    @PutMapping("/admin/{id}/status")
    public R<Void> updateOrderStatus(@PathVariable Long id, @RequestParam Integer status) {
        orderService.updateOrderStatus(id, status);
        return R.ok();
    }

    @ApiOperation("订单退款（管理员）")
    @PostMapping("/admin/{id}/refund")
    public R<Void> refundOrder(@PathVariable Long id, @RequestParam(required = false) String reason) {
        orderService.refundOrder(id, reason);
        return R.ok();
    }
}
