package com.flashcampus.user.controller;

import com.flashcampus.common.result.R;
import com.flashcampus.model.entity.Address;
import com.flashcampus.user.service.AddressService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地址控制器
 */
@Api(tags = "地址管理")
@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @ApiOperation("获取地址列表")
    @GetMapping("/list")
    public R<List<Address>> getAddressList(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(addressService.getAddressList(userId));
    }

    @ApiOperation("获取地址详情")
    @GetMapping("/{id}")
    public R<Address> getAddress(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return R.ok(addressService.getAddress(userId, id));
    }

    @ApiOperation("添加地址")
    @PostMapping
    public R<Void> addAddress(@RequestHeader("X-User-Id") Long userId, @RequestBody Address address) {
        addressService.addAddress(userId, address);
        return R.ok();
    }

    @ApiOperation("更新地址")
    @PutMapping("/{id}")
    public R<Void> updateAddress(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id, @RequestBody Address address) {
        address.setId(id);
        addressService.updateAddress(userId, address);
        return R.ok();
    }

    @ApiOperation("删除地址")
    @DeleteMapping("/{id}")
    public R<Void> deleteAddress(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        addressService.deleteAddress(userId, id);
        return R.ok();
    }

    @ApiOperation("设置默认地址")
    @PutMapping("/{id}/default")
    public R<Void> setDefaultAddress(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        addressService.setDefaultAddress(userId, id);
        return R.ok();
    }

    @ApiOperation("获取默认地址")
    @GetMapping("/default")
    public R<Address> getDefaultAddress(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(addressService.getDefaultAddress(userId));
    }
}
