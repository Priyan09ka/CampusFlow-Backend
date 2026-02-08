package com.school.sms.user.service;

import com.school.sms.auth.dto.LoginRequestDto;
import com.school.sms.auth.dto.LoginResponseDTO;
import com.school.sms.user.dto.UserResponseDto;
import com.school.sms.user.entity.User;
import org.springframework.http.ResponseEntity;

public interface UserService {
    User registerUser(User user);
    User getUserByEmail(String email);
//    public LoginResponseDTO login(LoginRequestDTO request);
    User getUserById(long id);
}
