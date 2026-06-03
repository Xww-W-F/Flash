package com.flashcampus.user.service;

import com.flashcampus.common.result.PageResult;
import com.flashcampus.model.dto.UserLoginDTO;
import com.flashcampus.model.dto.UserRegisterDTO;
import com.flashcampus.model.entity.User;
import com.flashcampus.model.vo.LoginVO;
import com.flashcampus.model.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    LoginVO register(UserRegisterDTO dto);

    /**
     * 用户登录
     */
    LoginVO login(UserLoginDTO dto);

    /**
     * 获取用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新用户信息
     */
    void updateUserInfo(Long userId, User user);

    /**
     * 获取用户列表（管理员）
     */
    PageResult<UserVO> getUserList(int page, int size, String keyword, String role, Integer status);

    /**
     * 获取用户详情（管理员）
     */
    UserVO getUserDetail(Long userId);

    /**
     * 更新用户状态（管理员）
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 生成验证码
     */
    String generateVerifyCode(String phone);

    /**
     * 验证验证码
     */
    boolean verifyCode(String phone, String code);
}
