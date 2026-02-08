package com.school.sms.user.dto;

import com.school.sms.user.entity.Role;
import lombok.Data;

@Data
public class UserResponseDto {
    private String name;
    private String email;
    private Role role;

}
