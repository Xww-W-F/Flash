package com.flashcampus.model.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 订单创建DTO
 */
@Data
public class OrderCreateDTO {

    /** 配送类型：1-外卖，2-快递，3-文件，4-物品 */
    @NotNull(message = "配送类型不能为空")
    private Integer deliveryType;

    /** 取货地址 */
    @NotBlank(message = "取货地址不能为空")
    private String pickupAddress;

    /** 取货纬度 */
    @NotNull(message = "取货纬度不能为空")
    private BigDecimal pickupLat;

    /** 取货经度 */
    @NotNull(message = "取货经度不能为空")
    private BigDecimal pickupLng;

    /** 取货联系人 */
    private String pickupContact;

    /** 取货联系电话 */
    private String pickupPhone;

    /** 收货地址 */
    @NotBlank(message = "收货地址不能为空")
    private String deliveryAddress;

    /** 收货纬度 */
    @NotNull(message = "收货纬度不能为空")
    private BigDecimal deliveryLat;

    /** 收货经度 */
    @NotNull(message = "收货经度不能为空")
    private BigDecimal deliveryLng;

    /** 收货联系人 */
    private String deliveryContact;

    /** 收货联系电话 */
    private String deliveryPhone;

    /** 物品描述 */
    private String itemDesc;

    /** 物品重量（kg） */
    private BigDecimal weight;

    /** 备注 */
    private String remark;
}
