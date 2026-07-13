package com.svbec.wiping.service;

import com.svbec.wiping.dto.AuthResponse;
import com.svbec.wiping.dto.LoginRequest;
import com.svbec.wiping.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
