package com.school.sms.user.controller;

import com.school.sms.dto.RegisterRequestDTO;
import com.school.sms.auth.dto.LoginRequestDto;
import com.school.sms.auth.dto.LoginResponseDTO;
import com.school.sms.auth.service.JwtService;
import com.school.sms.user.entity.User;
import com.school.sms.user.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserController {


}
