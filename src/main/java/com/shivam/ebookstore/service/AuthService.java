package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.auth.AuthResponse;
import com.shivam.ebookstore.dto.auth.LoginRequest;
import com.shivam.ebookstore.dto.auth.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
