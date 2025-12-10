package com.hongchen.smartwarehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hongchen.smartwarehouse.dto.request.LoginRequest;
import com.hongchen.smartwarehouse.dto.response.LoginResponse;
import com.hongchen.smartwarehouse.entity.User;
import com.hongchen.smartwarehouse.mapper.UserMapper;
import com.hongchen.smartwarehouse.service.AuthService;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public LoginResponse login(LoginRequest request) {
        LoginResponse response = new LoginResponse();
        
        // 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证密码（实际应使用加密比对，这里简化处理）
        if (!user.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 检查用户状态
        if (!"active".equals(user.getStatus())) {
            throw new RuntimeException("用户已被禁用");
        }
        
        // 生成 Token（简化实现，实际应使用 JWT）
        String token = UUID.randomUUID().toString();
        
        // 构建响应
        response.setToken(token);
        response.setUser(user);
        
        return response;
    }

    @Override
    public void logout(String token) {
        // 简化实现：实际应在 Redis 中存储失效的 token
        // 这里仅作为占位符
    }
}


