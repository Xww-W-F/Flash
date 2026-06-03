package com.flashcampus.user.service;

import com.flashcampus.common.result.PageResult;
import com.flashcampus.model.entity.Rider;
import com.flashcampus.model.vo.RiderVO;
import java.math.BigDecimal;

/**
 * 骑手服务接口
 */
public interface RiderService {

    /**
     * 申请成为骑手
     */
    void applyRider(Long userId, Rider rider);

    /**
     * 获取骑手信息
     */
    RiderVO getRiderInfo(Long userId);

    /**
     * 更新骑手位置
     */
    void updateLocation(Long userId, BigDecimal lat, BigDecimal lng);

    /**
     * 更新骑手状态
     */
    void updateStatus(Long userId, Integer status);

    /**
     * 获取骑手列表（管理员）
     */
    PageResult<RiderVO> getRiderList(int page, int size, String keyword, Integer status, Integer auditStatus);

    /**
     * 获取骑手详情（管理员）
     */
    RiderVO getRiderDetail(Long riderId);

    /**
     * 骑手审核（管理员）
     */
    void auditRider(Long riderId, Integer auditStatus, String remark);

    /**
     * 更新骑手统计
     */
    void updateRiderStats(Long riderId, BigDecimal deliveryFee);
}
