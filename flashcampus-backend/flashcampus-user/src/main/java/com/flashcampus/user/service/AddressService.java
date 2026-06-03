package com.flashcampus.user.service;

import com.flashcampus.model.entity.Address;
import java.util.List;

/**
 * 地址服务接口
 */
public interface AddressService {

    /**
     * 获取用户地址列表
     */
    List<Address> getAddressList(Long userId);

    /**
     * 获取地址详情
     */
    Address getAddress(Long userId, Long addressId);

    /**
     * 添加地址
     */
    void addAddress(Long userId, Address address);

    /**
     * 更新地址
     */
    void updateAddress(Long userId, Address address);

    /**
     * 删除地址
     */
    void deleteAddress(Long userId, Long addressId);

    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long userId, Long addressId);

    /**
     * 获取默认地址
     */
    Address getDefaultAddress(Long userId);
}
