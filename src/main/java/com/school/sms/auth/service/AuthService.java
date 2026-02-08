package com.school.sms.auth.service;

import com.school.sms.auth.dto.LoginRequestDto;
import com.school.sms.auth.dto.LoginResponseDTO;
import com.school.sms.auth.entity.RefreshToken;
import com.school.sms.auth.repository.RefreshTokenRepository;
import com.school.sms.user.entity.User;
import com.school.sms.user.entity.UserInstitute;
import com.school.sms.user.repository.UserInstituteRepository;
import com.school.sms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserInstituteRepository userInstituteRepository;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public LoginResponseDTO login(LoginRequestDto request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        LoginResponseDTO response = new LoginResponseDTO();

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            response.setSuccess(false);
            response.setMessage("Invalid email and password");
            return response;
        }

        // ===== ACCESS TOKEN =====
        UserInstitute ui = userInstituteRepository
                .findFirstByUser(user)
                .orElseThrow(() -> new RuntimeException("User not linked to any institute"));

        String accessToken = jwtService.generateAccessToken(
                user.getEmail(),
                ui.getRole().name(),
                ui.getInstitute().getId()
        );

        // ===== REFRESH TOKEN =====
        String jti = java.util.UUID.randomUUID().toString();
        String refreshToken = jwtService.generateRefreshToken(user.getEmail(), jti);

        // hash refresh token
        String tokenHash = DigestUtils.sha256Hex(refreshToken);

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setJti(jti);
        rt.setTokenHash(tokenHash);
        rt.setDeviceId(request.getDeviceId()); // add deviceId in LoginRequestDto
        rt.setUserAgentHash(
                DigestUtils.sha256Hex(request.getUserAgent())
        );
        rt.setExpiresAt(
                Instant.now().plusMillis(14L * 24 * 60 * 60 * 1000)
        );

        refreshTokenRepository.save(rt);

        // ===== RESPONSE =====
        response.setEmail(user.getEmail());
        response.setId(user.getId());
        response.setToken(accessToken);
        response.setSuccess(true);
        response.setMessage("Login Successfully!");

        // send refreshToken back to controller to set cookie
        response.setRefreshToken(refreshToken);
        return response;
    }

    public LoginResponseDTO refresh(String deviceId, String userAgent, String rawRefreshToken) {

        RefreshToken oldToken = jwtService
                .validateRefreshTokenWithDevice(rawRefreshToken, deviceId, userAgent);

        // revoke old
        oldToken.setRevoked(true);

        String email = jwtService.extractEmailFromRefresh(rawRefreshToken);
        String newJti = UUID.randomUUID().toString();
        String newRefresh = jwtService.generateRefreshToken(email, newJti);

        RefreshToken newToken = new RefreshToken();
        newToken.setUser(oldToken.getUser());
        newToken.setJti(newJti);
        newToken.setTokenHash(jwtService.hashToken(newRefresh));
        newToken.setDeviceId(deviceId);
        newToken.setUserAgentHash(oldToken.getUserAgentHash());
        newToken.setExpiresAt(
                Instant.now().plusMillis(14L * 24 * 60 * 60 * 1000)
        );

        oldToken.setReplacedBy(newToken);


        refreshTokenRepository.save(newToken);
        refreshTokenRepository.save(oldToken);
        UserInstitute ui = userInstituteRepository
                .findFirstByUser(oldToken.getUser())
                .orElseThrow(() -> new RuntimeException("No institute assigned"));

        String newAccess = jwtService.generateAccessToken(
                oldToken.getUser().getEmail(),
                ui.getRole().name(),
                ui.getInstitute().getId()
        );

        LoginResponseDTO dto = new LoginResponseDTO();
        dto.setToken(newAccess);
        dto.setRefreshToken(newRefresh);
        dto.setSuccess(true);
        dto.setMessage("Token refreshed");

        return dto;
    }
}
