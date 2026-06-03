package com.flashcampus.order.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flashcampus.common.constants.Constants;
import com.flashcampus.common.exception.BusinessException;
import com.flashcampus.common.result.PageResult;
import com.flashcampus.common.result.ResultCode;
import com.flashcampus.common.utils.DistanceUtil;
import com.flashcampus.model.dto.OrderCreateDTO;
import com.flashcampus.model.entity.Evaluation;
import com.flashcampus.model.entity.Order;
import com.flashcampus.model.vo.OrderVO;
import com.flashcampus.order.mapper.EvaluationMapper;
import com.flashcampus.order.mapper.OrderMapper;
import com.flashcampus.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final EvaluationMapper evaluationMapper;

    @Value("${delivery.base-fee:3.00}")
    private double baseFee;

    @Value("${delivery.base-distance:2.0}")
    private double baseDistance;

    @Value("${delivery.per-km-fee:1.00}")
    private double perKmFee;

    @Value("${delivery.free-weight:5.0}")
    private double freeWeight;

    @Value("${delivery.per-kg-fee:0.50}")
    private double perKgFee;

    @Value("${delivery.peak-fee:1.00}")
    private double peakFee;

    @Value("${delivery.peak-hours:11:30-13:00,17:30-19:00}")
    private String peakHours;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, OrderCreateDTO dto) {
        // 计算距离
        double distance = DistanceUtil.calculate(
                dto.getPickupLat().doubleValue(), dto.getPickupLng().doubleValue(),
                dto.getDeliveryLat().doubleValue(), dto.getDeliveryLng().doubleValue()
        );

        // 计算配送费
        BigDecimal deliveryFee = calculateDeliveryFee(
                dto.getPickupLat(), dto.getPickupLng(),
                dto.getDeliveryLat(), dto.getDeliveryLng(),
                dto.getWeight(), dto.getDeliveryType()
        );

        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setDeliveryType(dto.getDeliveryType());
        order.setPickupAddress(dto.getPickupAddress());
        order.setPickupLat(dto.getPickupLat());
        order.setPickupLng(dto.getPickupLng());
        order.setPickupContact(dto.getPickupContact());
        order.setPickupPhone(dto.getPickupPhone());
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setDeliveryLat(dto.getDeliveryLat());
        order.setDeliveryLng(dto.getDeliveryLng());
        order.setDeliveryContact(dto.getDeliveryContact());
        order.setDeliveryPhone(dto.getDeliveryPhone());
        order.setItemDesc(dto.getItemDesc());
        order.setWeight(dto.getWeight() != null ? dto.getWeight() : BigDecimal.ZERO);
        order.setRemark(dto.getRemark());
        order.setDeliveryFee(deliveryFee);
        order.setActualAmount(deliveryFee);
        order.setStatus(Constants.ORDER_STATUS_PENDING);

        orderMapper.insert(order);

        log.info("订单创建成功: orderNo={}, userId={}, deliveryFee={}", order.getOrderNo(), userId, deliveryFee);

        return convertToOrderVO(order, distance);
    }

    @Override
    public BigDecimal calculateDeliveryFee(BigDecimal pickupLat, BigDecimal pickupLng,
                                           BigDecimal deliveryLat, BigDecimal deliveryLng,
                                           BigDecimal weight, Integer deliveryType) {
        // 计算距离
        double distance = DistanceUtil.calculate(
                pickupLat.doubleValue(), pickupLng.doubleValue(),
                deliveryLat.doubleValue(), deliveryLng.doubleValue()
        );

        // 基础费
        BigDecimal fee = BigDecimal.valueOf(baseFee);

        // 距离加价
        if (distance > baseDistance) {
            double extraDistance = distance - baseDistance;
            fee = fee.add(BigDecimal.valueOf(extraDistance * perKmFee));
        }

        // 重量加价
        if (weight != null && weight.doubleValue() > freeWeight) {
            double extraWeight = weight.doubleValue() - freeWeight;
            fee = fee.add(BigDecimal.valueOf(extraWeight * perKgFee));
        }

        // 高峰时段加价
        if (isPeakHour()) {
            fee = fee.add(BigDecimal.valueOf(peakFee));
        }

        return fee.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public PageResult<OrderVO> getOrderList(Long userId, Integer status, int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> pageParam = new Page<>(page, size);
        Page<Order> result = orderMapper.selectPage(pageParam, wrapper);

        List<OrderVO> records = result.getRecords().stream()
                .map(order -> {
                    double distance = DistanceUtil.calculate(
                            order.getPickupLat().doubleValue(), order.getPickupLng().doubleValue(),
                            order.getDeliveryLat().doubleValue(), order.getDeliveryLng().doubleValue()
                    );
                    return convertToOrderVO(order, distance);
                })
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), records, page, size);
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        double distance = DistanceUtil.calculate(
                order.getPickupLat().doubleValue(), order.getPickupLng().doubleValue(),
                order.getDeliveryLat().doubleValue(), order.getDeliveryLng().doubleValue()
        );
        return convertToOrderVO(order, distance);
    }

    @Override
    public OrderVO getOrderDetailAdmin(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        double distance = DistanceUtil.calculate(
                order.getPickupLat().doubleValue(), order.getPickupLng().doubleValue(),
                order.getDeliveryLat().doubleValue(), order.getDeliveryLng().doubleValue()
        );
        return convertToOrderVO(order, distance);
    }

    @Override
    public PageResult<OrderVO> getOrderListAdmin(String keyword, Integer status, Integer deliveryType,
                                                  int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Order::getOrderNo, keyword)
                    .or().like(Order::getPickupAddress, keyword)
                    .or().like(Order::getDeliveryAddress, keyword));
        }

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        if (deliveryType != null) {
            wrapper.eq(Order::getDeliveryType, deliveryType);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> pageParam = new Page<>(page, size);
        Page<Order> result = orderMapper.selectPage(pageParam, wrapper);

        List<OrderVO> records = result.getRecords().stream()
                .map(order -> {
                    double distance = DistanceUtil.calculate(
                            order.getPickupLat().doubleValue(), order.getPickupLng().doubleValue(),
                            order.getDeliveryLat().doubleValue(), order.getDeliveryLng().doubleValue()
                    );
                    return convertToOrderVO(order, distance);
                })
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), records, page, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 只有待支付和待接单状态可以取消
        if (order.getStatus() != Constants.ORDER_STATUS_UNPAID
                && order.getStatus() != Constants.ORDER_STATUS_PENDING) {
            throw new BusinessException(ResultCode.ORDER_CANCEL_FAILED);
        }

        order.setStatus(Constants.ORDER_STATUS_CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        orderMapper.updateById(order);

        log.info("订单取消成功: orderId={}, reason={}", orderId, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        if (order.getStatus() != Constants.ORDER_STATUS_DELIVERED) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(Constants.ORDER_STATUS_COMPLETED);
        order.setCompleteTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("订单确认收货: orderId={}", orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluateOrder(Long userId, Long orderId, Integer rating, String content, String tags) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        if (order.getStatus() != Constants.ORDER_STATUS_COMPLETED) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 检查是否已评价
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Evaluation::getOrderId, orderId);
        if (evaluationMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("订单已评价");
        }

        // 创建评价
        Evaluation evaluation = new Evaluation();
        evaluation.setOrderId(orderId);
        evaluation.setUserId(userId);
        evaluation.setRiderId(order.getRiderId());
        evaluation.setRating(rating);
        evaluation.setContent(content);
        evaluation.setTags(tags);
        evaluationMapper.insert(evaluation);

        log.info("订单评价成功: orderId={}, rating={}", orderId, rating);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderStatus(Long orderId, Integer status) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        order.setStatus(status);
        orderMapper.updateById(order);

        log.info("订单状态更新: orderId={}, status={}", orderId, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOrder(Long riderId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        if (order.getStatus() != Constants.ORDER_STATUS_PENDING) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setRiderId(riderId);
        order.setStatus(Constants.ORDER_STATUS_ACCEPTED);
        order.setAcceptTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("骑手接单: riderId={}, orderId={}", riderId, orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pickupOrder(Long riderId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getRiderId().equals(riderId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        if (order.getStatus() != Constants.ORDER_STATUS_ACCEPTED) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(Constants.ORDER_STATUS_PICKING);
        order.setPickupTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("骑手取货: riderId={}, orderId={}", riderId, orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliverOrder(Long riderId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getRiderId().equals(riderId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        if (order.getStatus() != Constants.ORDER_STATUS_PICKING
                && order.getStatus() != Constants.ORDER_STATUS_DELIVERING) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(Constants.ORDER_STATUS_DELIVERED);
        order.setDeliveryTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("骑手送达: riderId={}, orderId={}", riderId, orderId);
    }

    @Override
    public PageResult<OrderVO> getAvailableOrders(Long riderId, int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, Constants.ORDER_STATUS_PENDING)
                .isNull(Order::getRiderId)
                .orderByDesc(Order::getCreateTime);

        Page<Order> pageParam = new Page<>(page, size);
        Page<Order> result = orderMapper.selectPage(pageParam, wrapper);

        List<OrderVO> records = result.getRecords().stream()
                .map(order -> {
                    double distance = DistanceUtil.calculate(
                            order.getPickupLat().doubleValue(), order.getPickupLng().doubleValue(),
                            order.getDeliveryLat().doubleValue(), order.getDeliveryLng().doubleValue()
                    );
                    return convertToOrderVO(order, distance);
                })
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), records, page, size);
    }

    @Override
    public PageResult<OrderVO> getRiderOrders(Long riderId, Integer status, int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getRiderId, riderId);

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> pageParam = new Page<>(page, size);
        Page<Order> result = orderMapper.selectPage(pageParam, wrapper);

        List<OrderVO> records = result.getRecords().stream()
                .map(order -> {
                    double distance = DistanceUtil.calculate(
                            order.getPickupLat().doubleValue(), order.getPickupLng().doubleValue(),
                            order.getDeliveryLat().doubleValue(), order.getDeliveryLng().doubleValue()
                    );
                    return convertToOrderVO(order, distance);
                })
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), records, page, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        order.setStatus(Constants.ORDER_STATUS_REFUNDED);
        orderMapper.updateById(order);

        log.info("订单退款: orderId={}, reason={}", orderId, reason);
    }

    /**
     * 生成订单编号
     */
    private String generateOrderNo() {
        return "FC" + IdUtil.getSnowflakeNextIdStr();
    }

    /**
     * 判断是否高峰时段
     */
    private boolean isPeakHour() {
        LocalTime now = LocalTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        String[] periods = peakHours.split(",");
        for (String period : periods) {
            String[] times = period.split("-");
            LocalTime start = LocalTime.parse(times[0], formatter);
            LocalTime end = LocalTime.parse(times[1], formatter);

            if (now.isAfter(start) && now.isBefore(end)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取配送类型名称
     */
    private String getDeliveryTypeName(Integer type) {
        if (type == null) return "未知";
        switch (type) {
            case Constants.DELIVERY_TYPE_FOOD: return "外卖配送";
            case Constants.DELIVERY_TYPE_EXPRESS: return "快递代取";
            case Constants.DELIVERY_TYPE_DOCUMENT: return "文件送达";
            case Constants.DELIVERY_TYPE_ITEM: return "物品配送";
            default: return "未知";
        }
    }

    /**
     * 获取订单状态名称
     */
    private String getStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case Constants.ORDER_STATUS_UNPAID: return "待支付";
            case Constants.ORDER_STATUS_PENDING: return "待接单";
            case Constants.ORDER_STATUS_ACCEPTED: return "已接单";
            case Constants.ORDER_STATUS_PICKING: return "取货中";
            case Constants.ORDER_STATUS_DELIVERING: return "配送中";
            case Constants.ORDER_STATUS_DELIVERED: return "已送达";
            case Constants.ORDER_STATUS_COMPLETED: return "已完成";
            case Constants.ORDER_STATUS_CANCELLED: return "已取消";
            case Constants.ORDER_STATUS_REFUNDED: return "已退款";
            default: return "未知";
        }
    }

    /**
     * 转换为OrderVO
     */
    private OrderVO convertToOrderVO(Order order, double distance) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setDeliveryTypeName(getDeliveryTypeName(order.getDeliveryType()));
        vo.setStatusName(getStatusName(order.getStatus()));
        vo.setDistance(distance);
        return vo;
    }
}
