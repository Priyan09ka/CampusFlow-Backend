package com.school.sms.auth.controller;

import com.school.sms.auth.dto.LoginRequestDto;
import com.school.sms.auth.dto.LoginResponseDTO;
import com.school.sms.auth.entity.RefreshToken;
import com.school.sms.auth.service.AuthService;
import com.school.sms.auth.service.JwtService;
import com.school.sms.dto.RegisterRequestDTO;
import com.school.sms.user.entity.User;
import com.school.sms.user.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RequestMapping("/auth")
@RestController
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> loginUser(
            @RequestBody LoginRequestDto dto,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        dto.setDeviceId(request.getHeader("X-Device-Id"));
        dto.setUserAgent(request.getHeader("User-Agent"));
        LoginResponseDTO loginResponseDTO = authService.login(dto);
        if(loginResponseDTO.isSuccess()) {
            response.addCookie(JwtService.generateRefreshCookie(loginResponseDTO.getRefreshToken()));
        }
        return ResponseEntity.ok(loginResponseDTO);
    }

    @PostMapping("/register")
    public User registerUser(@RequestBody RegisterRequestDTO request){
        User user=new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());
        user.setStatus(request.getStatus());
        return userService.registerUser(user);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> refreshToken(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String rawRefreshToken = null;

        for (Cookie c : request.getCookies()) {
            if ("refreshToken".equals(c.getName())) {
                rawRefreshToken = c.getValue();
                break;
            }
        }

        if (rawRefreshToken == null) {
            return ResponseEntity.status(401).build();
        }

        String userAgent = request.getHeader("User-Agent");
        String deviceId = request.getHeader("X-Device-Id");

        LoginResponseDTO dto =
                authService.refresh(deviceId, userAgent, rawRefreshToken);

        response.addCookie(JwtService.generateRefreshCookie(dto.getRefreshToken()));

        return ResponseEntity.ok(dto);
    }
}
