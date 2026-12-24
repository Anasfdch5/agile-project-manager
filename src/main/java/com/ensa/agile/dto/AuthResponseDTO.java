package com.ensa.agile.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AuthResponseDTO {

    private String token;
    private String type;
    private long expiresIn;
    private UserResponseDTO user;
}