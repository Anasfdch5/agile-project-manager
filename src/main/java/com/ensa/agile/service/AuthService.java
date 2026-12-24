package com.ensa.agile.service;

import com.ensa.agile.dto.AuthResponseDTO;
import com.ensa.agile.dto.LoginRequestDTO;
import com.ensa.agile.dto.RegisterRequestDTO;
import com.ensa.agile.dto.UserResponseDTO;

public interface AuthService {

    AuthResponseDTO register(RegisterRequestDTO request);

    AuthResponseDTO login(LoginRequestDTO request);

    UserResponseDTO getCurrentUser();
}