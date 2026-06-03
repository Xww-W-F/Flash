package com.flashcampus.user.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flashcampus.common.constants.Constants;
import com.flashcampus.common.exception.BusinessException;
import com.flashcampus.common.result.PageResult;
import com.flashcampus.common.result.ResultCode;
import com.flashcampus.common.utils.JwtUtil;
import com.flashcampus.model.dto.UserLoginDTO;
import com.flashcampus.model.dto.UserRegisterDTO;
import com.flashcampus.model.entity.User;
import com.flashcampus.model.entity.Wallet;
import com.flashcampus.model.vo.LoginVO;
import com.flashcampus.model.vo.UserVO;
import com.flashcampus.user.mapper.UserMapper;
import com.flashcampus.user.mapper.WalletMapper;
import com.flashcampus.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final WalletMapper walletMapper;
    private final StringRedisTemplate redisTemplate;
    
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(UserRegisterDTO dto) {
        // 验证验证码
        if (!verifyCode(dto.getPhone(), dto.getCode())) {
            throw new BusinessException(ResultCode.VERIFY_CODE_ERROR);
        }
        
        // 检查手机号是否已注册
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, dto.getPhone());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.USER_EXISTS);
        }
        
        // 创建用户
        User user = new User();
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : "用户" + dto.getPhone().substring(7));
        user.setRole(dto.getRole());
        user.setStatus(Constants.USER_STATUS_NORMAL);
        userMapper.insert(user);
        
        // 创建钱包
        Wallet wallet = new Wallet();
        wallet.setUserId(user.getId());
        walletMapper.insert(wallet);
        
        // 生成Token
        String token = JwtUtil.generateToken(user.getId(), user.getPhone(), user.getRole());
        
        // 删除验证码
        redisTemplate.delete(Constants.REDIS_CODE_PREFIX + dto.getPhone());
        
        // 构建返回数据
        UserVO userVO = convertToUserVO(user);
        return LoginVO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(7 * 24 * 3600L)
                .user(userVO)
                .build();
    }

    @Override
    public LoginVO login(UserLoginDTO dto) {
        // 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, dto.getPhone());
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 验证密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }
        
        // 检查用户状态
        if (user.getStatus() == Constants.USER_STATUS_DISABLED) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        
        // 生成Token
        String token = JwtUtil.generateToken(user.getId(), user.getPhone(), user.getRole());
        
        // 构建返回数据
        UserVO userVO = convertToUserVO(user);
        return LoginVO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(7 * 24 * 3600L)
                .user(userVO)
                .build();
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return convertToUserVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(Long userId, User user) {
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 更新允许修改的字段
        if (StrUtil.isNotBlank(user.getNickname())) {
            existUser.setNickname(user.getNickname());
        }
        if (StrUtil.isNotBlank(user.getAvatar())) {
            existUser.setAvatar(user.getAvatar());
        }
        
        userMapper.updateById(existUser);
    }

    @Override
    public PageResult<UserVO> getUserList(int page, int size, String keyword, String role, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 关键字搜索
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(User::getPhone, keyword)
                    .or().like(User::getNickname, keyword));
        }
        
        // 角色筛选
        if (StrUtil.isNotBlank(role)) {
            wrapper.eq(User::getRole, role);
        }
        
        // 状态筛选
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        
        Page<User> pageParam = new Page<>(page, size);
        Page<User> result = userMapper.selectPage(pageParam, wrapper);
        
        List<UserVO> records = result.getRecords().stream()
                .map(this::convertToUserVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getTotal(), records, page, size);
    }

    @Override
    public UserVO getUserDetail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return convertToUserVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("用户状态更新成功: userId={}, status={}", userId, status);
    }

    @Override
    public String generateVerifyCode(String phone) {
        // 生成6位验证码
        String code = RandomUtil.randomNumbers(6);
        
        // 存储到Redis，5分钟过期
        redisTemplate.opsForValue().set(
                Constants.REDIS_CODE_PREFIX + phone,
                code,
                5,
                TimeUnit.MINUTES
        );
        
        log.info("验证码已生成: phone={}, code={}", phone, code);
        
        // TODO: 调用短信服务发送验证码
        // 目前直接返回验证码用于测试
        return code;
    }

    @Override
    public boolean verifyCode(String phone, String code) {
        String cachedCode = redisTemplate.opsForValue().get(Constants.REDIS_CODE_PREFIX + phone);
        
        // 测试环境：允许使用 888888 作为万能验证码
        if ("888888".equals(code)) {
            return true;
        }
        
        return code.equals(cachedCode);
    }

    /**
     * 转换为UserVO
     */
    private UserVO convertToUserVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        // 手机号脱敏
        if (vo.getPhone() != null && vo.getPhone().length() == 11) {
            vo.setPhone(vo.getPhone().substring(0, 3) + "****" + vo.getPhone().substring(7));
        }
        return vo;
    }
}
