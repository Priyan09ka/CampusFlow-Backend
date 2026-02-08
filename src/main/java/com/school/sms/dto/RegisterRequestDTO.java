package com.school.sms.dto;

import com.school.sms.user.entity.Role;
import com.school.sms.user.entity.Status;
import lombok.Data;

@Data
public class RegisterRequestDTO {
    private String name;
    private String email;
    private String password;
    private Role role;
    private Status status;
}
