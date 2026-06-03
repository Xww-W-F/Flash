package com.flashcampus.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flashcampus.common.constants.Constants;
import com.flashcampus.common.exception.BusinessException;
import com.flashcampus.common.result.PageResult;
import com.flashcampus.common.result.ResultCode;
import com.flashcampus.model.entity.Rider;
import com.flashcampus.model.entity.User;
import com.flashcampus.model.vo.RiderVO;
import com.flashcampus.user.mapper.RiderMapper;
import com.flashcampus.user.mapper.UserMapper;
import com.flashcampus.user.service.RiderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 骑手服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RiderServiceImpl implements RiderService {

    private final RiderMapper riderMapper;
    private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyRider(Long userId, Rider rider) {
        // 检查是否已申请
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rider::getUserId, userId);
        if (riderMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.RIDER_ALREADY_EXISTS);
        }
        
        // 创建骑手信息
        rider.setUserId(userId);
        rider.setAuditStatus(Constants.AUDIT_STATUS_PENDING);
        rider.setStatus(Constants.RIDER_STATUS_OFFLINE);
        rider.setRating(new BigDecimal("5.00"));
        rider.setTotalOrders(0);
        rider.setTodayOrders(0);
        rider.setTotalIncome(BigDecimal.ZERO);
        rider.setTodayIncome(BigDecimal.ZERO);
        riderMapper.insert(rider);
        
        log.info("骑手申请提交成功: userId={}", userId);
    }

    @Override
    public RiderVO getRiderInfo(Long userId) {
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rider::getUserId, userId);
        Rider rider = riderMapper.selectOne(wrapper);
        
        if (rider == null) {
            throw new BusinessException(ResultCode.RIDER_NOT_FOUND);
        }
        
        return convertToRiderVO(rider);
    }

    @Override
    public void updateLocation(Long userId, BigDecimal lat, BigDecimal lng) {
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rider::getUserId, userId);
        Rider rider = riderMapper.selectOne(wrapper);
        
        if (rider == null) {
            throw new BusinessException(ResultCode.RIDER_NOT_FOUND);
        }
        
        rider.setCurrentLat(lat);
        rider.setCurrentLng(lng);
        riderMapper.updateById(rider);
        
        // 更新Redis GEO位置
        redisTemplate.opsForGeo().add(
                Constants.REDIS_RIDER_LOCATION,
                new org.springframework.data.geo.Point(lng.doubleValue(), lat.doubleValue()),
                String.valueOf(userId)
        );
        
        log.debug("骑手位置更新: userId={}, lat={}, lng={}", userId, lat, lng);
    }

    @Override
    public void updateStatus(Long userId, Integer status) {
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rider::getUserId, userId);
        Rider rider = riderMapper.selectOne(wrapper);
        
        if (rider == null) {
            throw new BusinessException(ResultCode.RIDER_NOT_FOUND);
        }
        
        rider.setStatus(status);
        riderMapper.updateById(rider);
        
        // 更新Redis状态
        redisTemplate.opsForValue().set(
                Constants.REDIS_RIDER_STATUS_PREFIX + userId,
                String.valueOf(status)
        );
        
        log.info("骑手状态更新: userId={}, status={}", userId, status);
    }

    @Override
    public PageResult<RiderVO> getRiderList(int page, int size, String keyword, Integer status, Integer auditStatus) {
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        
        // 关键字搜索（通过userId关联用户表查询）
        // 这里简化处理，实际应该JOIN查询
        
        // 状态筛选
        if (status != null) {
            wrapper.eq(Rider::getStatus, status);
        }
        
        // 审核状态筛选
        if (auditStatus != null) {
            wrapper.eq(Rider::getAuditStatus, auditStatus);
        }
        
        wrapper.orderByDesc(Rider::getCreateTime);
        
        Page<Rider> pageParam = new Page<>(page, size);
        Page<Rider> result = riderMapper.selectPage(pageParam, wrapper);
        
        List<RiderVO> records = result.getRecords().stream()
                .map(this::convertToRiderVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getTotal(), records, page, size);
    }

    @Override
    public RiderVO getRiderDetail(Long riderId) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException(ResultCode.RIDER_NOT_FOUND);
        }
        return convertToRiderVO(rider);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRider(Long riderId, Integer auditStatus, String remark) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException(ResultCode.RIDER_NOT_FOUND);
        }
        
        rider.setAuditStatus(auditStatus);
        rider.setAuditRemark(remark);
        riderMapper.updateById(rider);
        
        // 如果审核通过，更新用户角色
        if (auditStatus == Constants.AUDIT_STATUS_APPROVED) {
            User user = userMapper.selectById(rider.getUserId());
            if (user != null) {
                user.setRole(Constants.ROLE_RIDER);
                userMapper.updateById(user);
            }
        }
        
        log.info("骑手审核完成: riderId={}, auditStatus={}, remark={}", riderId, auditStatus, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRiderStats(Long riderId, BigDecimal deliveryFee) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            return;
        }
        
        rider.setTotalOrders(rider.getTotalOrders() + 1);
        rider.setTodayOrders(rider.getTodayOrders() + 1);
        rider.setTotalIncome(rider.getTotalIncome().add(deliveryFee));
        rider.setTodayIncome(rider.getTodayIncome().add(deliveryFee));
        riderMapper.updateById(rider);
        
        log.debug("骑手统计更新: riderId={}, deliveryFee={}", riderId, deliveryFee);
    }

    /**
     * 转换为RiderVO
     */
    private RiderVO convertToRiderVO(Rider rider) {
        RiderVO vo = new RiderVO();
        vo.setId(rider.getId());
        vo.setUserId(rider.getUserId());
        vo.setRealName(rider.getRealName());
        vo.setStudentId(rider.getStudentId());
        vo.setSchoolName(rider.getSchoolName());
        vo.setAuditStatus(rider.getAuditStatus());
        vo.setAuditRemark(rider.getAuditRemark());
        vo.setStatus(rider.getStatus());
        vo.setCurrentLat(rider.getCurrentLat());
        vo.setCurrentLng(rider.getCurrentLng());
        vo.setRating(rider.getRating());
        vo.setTotalOrders(rider.getTotalOrders());
        vo.setTodayOrders(rider.getTodayOrders());
        vo.setTotalIncome(rider.getTotalIncome());
        vo.setTodayIncome(rider.getTodayIncome());
        vo.setCreateTime(rider.getCreateTime());
        
        // 获取用户信息
        User user = userMapper.selectById(rider.getUserId());
        if (user != null) {
            vo.setPhone(user.getPhone());
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
        }
        
        return vo;
    }
}
