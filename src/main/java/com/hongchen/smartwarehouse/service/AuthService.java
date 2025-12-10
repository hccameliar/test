package com.hongchen.smartwarehouse.service;

import com.hongchen.smartwarehouse.dto.request.LoginRequest;
import com.hongchen.smartwarehouse.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void logout(String token);
}


