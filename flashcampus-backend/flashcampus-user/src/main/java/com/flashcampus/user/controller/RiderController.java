package com.flashcampus.user.controller;

import com.flashcampus.common.result.PageResult;
import com.flashcampus.common.result.R;
import com.flashcampus.model.entity.Rider;
import com.flashcampus.model.vo.RiderVO;
import com.flashcampus.user.service.RiderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 骑手控制器
 */
@Api(tags = "骑手管理")
@RestController
@RequestMapping("/api/rider")
@RequiredArgsConstructor
public class RiderController {

    private final RiderService riderService;

    @ApiOperation("申请成为骑手")
    @PostMapping("/apply")
    public R<Void> applyRider(@RequestHeader("X-User-Id") Long userId, @RequestBody Rider rider) {
        riderService.applyRider(userId, rider);
        return R.ok();
    }

    @ApiOperation("获取骑手信息")
    @GetMapping("/info")
    public R<RiderVO> getRiderInfo(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(riderService.getRiderInfo(userId));
    }

    @ApiOperation("更新骑手位置")
    @PutMapping("/location")
    public R<Void> updateLocation(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lng) {
        riderService.updateLocation(userId, lat, lng);
        return R.ok();
    }

    @ApiOperation("更新骑手状态")
    @PutMapping("/status")
    public R<Void> updateStatus(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Integer status) {
        riderService.updateStatus(userId, status);
        return R.ok();
    }

    @ApiOperation("获取骑手列表（管理员）")
    @GetMapping("/admin/list")
    public R<PageResult<RiderVO>> getRiderList(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size,
            @ApiParam("关键字") @RequestParam(required = false) String keyword,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            @ApiParam("审核状态") @RequestParam(required = false) Integer auditStatus) {
        return R.ok(riderService.getRiderList(page, size, keyword, status, auditStatus));
    }

    @ApiOperation("获取骑手详情（管理员）")
    @GetMapping("/admin/{id}")
    public R<RiderVO> getRiderDetail(@PathVariable Long id) {
        return R.ok(riderService.getRiderDetail(id));
    }

    @ApiOperation("骑手审核（管理员）")
    @PostMapping("/admin/{id}/audit")
    public R<Void> auditRider(
            @PathVariable Long id,
            @RequestParam Integer auditStatus,
            @RequestParam(required = false) String remark) {
        riderService.auditRider(id, auditStatus, remark);
        return R.ok();
    }
}
