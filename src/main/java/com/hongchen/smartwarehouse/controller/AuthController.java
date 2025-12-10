package com.hongchen.smartwarehouse.controller;

import com.hongchen.smartwarehouse.common.Result;
import com.hongchen.smartwarehouse.dto.request.LoginRequest;
import com.hongchen.smartwarehouse.dto.response.LoginResponse;
import com.hongchen.smartwarehouse.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证管理控制器
 * 处理用户登录、登出等认证相关操作
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户登录
     * 验证用户名和密码，返回 Token 和用户信息
     *
     * @param request 登录请求，包含用户名和密码
     * @return 登录响应，包含 Token 和用户信息
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success(response);
    }

    /**
     * 用户登出
     * 使当前 Token 失效
     *
     * @param token 认证令牌（从 Authorization 请求头获取）
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return Result.success(null);
    }
}


