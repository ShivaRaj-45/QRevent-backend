package com.qrevent.service;

import com.qrevent.dto.LoginRequest;
import com.qrevent.dto.RegisterRequest;
import com.qrevent.dto.ResponseDTOs.AuthResponse;
import com.qrevent.dto.ResponseDTOs.UserResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(String refreshToken);

    UserResponse getCurrentUser(String email);

    void changePassword(String email, String oldPassword, String newPassword);
}
