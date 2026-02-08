package com.school.sms.user.service;

import com.school.sms.auth.dto.LoginRequestDto;
import com.school.sms.auth.dto.LoginResponseDTO;
import com.school.sms.auth.service.JwtService;
import com.school.sms.user.entity.User;
import com.school.sms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    @Override
    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())){
            throw new RuntimeException("User with this email "+ user.getEmail() + " already exist");
        }
        user.setPassword(encoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User getUserByEmail(String email) {
        return null;
    }

    @Override
    public User getUserById(long id) {
        return null;
    }
}
