package com.ecommerce.service;

import com.ecommerce.dto.AuthDto;

public interface AuthService {
    AuthDto.AuthResponse login(AuthDto.LoginRequest request);
    AuthDto.AuthResponse register(AuthDto.RegisterRequest request);
}
