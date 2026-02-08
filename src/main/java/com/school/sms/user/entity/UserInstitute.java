package com.school.sms.user.entity;

import com.school.sms.platform.institute.entity.Institute;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class UserInstitute {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Institute institute;

    @Enumerated(EnumType.STRING)
    private Role role;
}
