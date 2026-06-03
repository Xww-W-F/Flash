package com.flashcampus.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flashcampus.common.exception.BusinessException;
import com.flashcampus.common.result.ResultCode;
import com.flashcampus.model.entity.Address;
import com.flashcampus.user.mapper.AddressMapper;
import com.flashcampus.user.service.AddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 地址服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressMapper addressMapper;

    @Override
    public List<Address> getAddressList(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getUpdateTime);
        return addressMapper.selectList(wrapper);
    }

    @Override
    public Address getAddress(Long userId, Long addressId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getId, addressId)
                .eq(Address::getUserId, userId);
        Address address = addressMapper.selectOne(wrapper);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAddress(Long userId, Address address) {
        address.setUserId(userId);
        
        // 如果是默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        }
        
        // 如果是第一个地址，设为默认
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        if (addressMapper.selectCount(wrapper) == 0) {
            address.setIsDefault(1);
        }
        
        addressMapper.insert(address);
        log.info("地址添加成功: userId={}, addressId={}", userId, address.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, Address address) {
        // 验证地址归属
        Address existAddress = getAddress(userId, address.getId());
        
        // 如果设置为默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        }
        
        // 更新字段
        if (address.getName() != null) {
            existAddress.setName(address.getName());
        }
        if (address.getAddress() != null) {
            existAddress.setAddress(address.getAddress());
        }
        if (address.getLat() != null) {
            existAddress.setLat(address.getLat());
        }
        if (address.getLng() != null) {
            existAddress.setLng(address.getLng());
        }
        if (address.getContact() != null) {
            existAddress.setContact(address.getContact());
        }
        if (address.getPhone() != null) {
            existAddress.setPhone(address.getPhone());
        }
        if (address.getIsDefault() != null) {
            existAddress.setIsDefault(address.getIsDefault());
        }
        
        addressMapper.updateById(existAddress);
        log.info("地址更新成功: userId={}, addressId={}", userId, address.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long addressId) {
        // 验证地址归属
        Address address = getAddress(userId, addressId);
        
        addressMapper.deleteById(addressId);
        
        // 如果删除的是默认地址，将第一个地址设为默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Address::getUserId, userId)
                    .last("LIMIT 1");
            Address firstAddress = addressMapper.selectOne(wrapper);
            if (firstAddress != null) {
                firstAddress.setIsDefault(1);
                addressMapper.updateById(firstAddress);
            }
        }
        
        log.info("地址删除成功: userId={}, addressId={}", userId, addressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        // 验证地址归属
        getAddress(userId, addressId);
        
        // 取消其他默认地址
        clearDefaultAddress(userId);
        
        // 设置为默认地址
        Address address = addressMapper.selectById(addressId);
        address.setIsDefault(1);
        addressMapper.updateById(address);
        
        log.info("默认地址设置成功: userId={}, addressId={}", userId, addressId);
    }

    @Override
    public Address getDefaultAddress(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, 1);
        return addressMapper.selectOne(wrapper);
    }

    /**
     * 清除用户的所有默认地址
     */
    private void clearDefaultAddress(Long userId) {
        Address update = new Address();
        update.setIsDefault(0);
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, 1);
        addressMapper.update(update, wrapper);
    }
}
