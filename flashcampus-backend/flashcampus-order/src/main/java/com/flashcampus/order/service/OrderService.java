package com.flashcampus.order.service;

import com.flashcampus.common.result.PageResult;
import com.flashcampus.model.dto.OrderCreateDTO;
import com.flashcampus.model.entity.Order;
import com.flashcampus.model.vo.OrderVO;
import java.math.BigDecimal;

/**
 * 订单服务接口
 */
public interface OrderService {

    /**
     * 创建订单
     */
    OrderVO createOrder(Long userId, OrderCreateDTO dto);

    /**
     * 计算配送费
     */
    BigDecimal calculateDeliveryFee(BigDecimal pickupLat, BigDecimal pickupLng, 
                                     BigDecimal deliveryLat, BigDecimal deliveryLng,
                                     BigDecimal weight, Integer deliveryType);

    /**
     * 获取订单列表
     */
    PageResult<OrderVO> getOrderList(Long userId, Integer status, int page, int size);

    /**
     * 获取订单详情
     */
    OrderVO getOrderDetail(Long userId, Long orderId);

    /**
     * 获取订单详情（管理员）
     */
    OrderVO getOrderDetailAdmin(Long orderId);

    /**
     * 获取订单列表（管理员）
     */
    PageResult<OrderVO> getOrderListAdmin(String keyword, Integer status, Integer deliveryType, 
                                           int page, int size);

    /**
     * 取消订单
     */
    void cancelOrder(Long userId, Long orderId, String reason);

    /**
     * 确认收货
     */
    void confirmOrder(Long userId, Long orderId);

    /**
     * 评价订单
     */
    void evaluateOrder(Long userId, Long orderId, Integer rating, String content, String tags);

    /**
     * 更新订单状态
     */
    void updateOrderStatus(Long orderId, Integer status);

    /**
     * 骑手接单
     */
    void acceptOrder(Long riderId, Long orderId);

    /**
     * 骑手取货
     */
    void pickupOrder(Long riderId, Long orderId);

    /**
     * 骑手送达
     */
    void deliverOrder(Long riderId, Long orderId);

    /**
     * 获取待接单订单列表（骑手）
     */
    PageResult<OrderVO> getAvailableOrders(Long riderId, int page, int size);

    /**
     * 获取骑手进行中的订单
     */
    PageResult<OrderVO> getRiderOrders(Long riderId, Integer status, int page, int size);

    /**
     * 订单退款（管理员）
     */
    void refundOrder(Long orderId, String reason);
}
