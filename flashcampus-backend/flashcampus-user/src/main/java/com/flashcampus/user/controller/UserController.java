package com.flashcampus.user.controller;

import com.flashcampus.common.result.PageResult;
import com.flashcampus.common.result.R;
import com.flashcampus.model.dto.UserLoginDTO;
import com.flashcampus.model.dto.UserRegisterDTO;
import com.flashcampus.model.entity.User;
import com.flashcampus.model.vo.LoginVO;
import com.flashcampus.model.vo.UserVO;
import com.flashcampus.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户控制器
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public R<LoginVO> register(@Valid @RequestBody UserRegisterDTO dto) {
        return R.ok(userService.register(dto));
    }

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody UserLoginDTO dto) {
        return R.ok(userService.login(dto));
    }

    @ApiOperation("获取验证码")
    @GetMapping("/code")
    public R<String> getCode(@RequestParam String phone) {
        return R.ok(userService.generateVerifyCode(phone));
    }

    @ApiOperation("获取用户信息")
    @GetMapping("/info")
    public R<UserVO> getUserInfo(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(userService.getUserInfo(userId));
    }

    @ApiOperation("更新用户信息")
    @PutMapping("/info")
    public R<Void> updateUserInfo(@RequestHeader("X-User-Id") Long userId, @RequestBody User user) {
        userService.updateUserInfo(userId, user);
        return R.ok();
    }

    @ApiOperation("获取用户列表（管理员）")
    @GetMapping("/admin/list")
    public R<PageResult<UserVO>> getUserList(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size,
            @ApiParam("关键字") @RequestParam(required = false) String keyword,
            @ApiParam("角色") @RequestParam(required = false) String role,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        return R.ok(userService.getUserList(page, size, keyword, role, status));
    }

    @ApiOperation("获取用户详情（管理员）")
    @GetMapping("/admin/{id}")
    public R<UserVO> getUserDetail(@PathVariable Long id) {
        return R.ok(userService.getUserDetail(id));
    }

    @ApiOperation("更新用户状态（管理员）")
    @PutMapping("/admin/{id}/status")
    public R<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return R.ok();
    }
}
