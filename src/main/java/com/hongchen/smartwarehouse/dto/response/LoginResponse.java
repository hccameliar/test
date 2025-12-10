package com.hongchen.smartwarehouse.dto.response;

import com.hongchen.smartwarehouse.entity.User;
import lombok.Data;

@Data
public class LoginResponse {

    private String token;
    private User user;
}


