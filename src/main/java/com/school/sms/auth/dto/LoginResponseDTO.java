package com.school.sms.auth.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class LoginResponseDTO {
    private long id;
    private String email;
    private boolean success;
    private String message;
    private String token;
    private String refreshToken;
}
