package com.school.sms.user.repository;

import com.school.sms.platform.institute.entity.Institute;
import com.school.sms.user.entity.Role;
import com.school.sms.user.entity.User;
import com.school.sms.user.entity.UserInstitute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserInstituteRepository extends JpaRepository<UserInstitute, Long> {
    // Used at login
    Optional<UserInstitute> findFirstByUser(User user);

    // For institute selection screen
    List<UserInstitute> findAllByUser(User user);

    // Check role inside institute
    Optional<UserInstitute> findByUserAndInstitute(User user, Institute institute);

    // All users of an institute
    List<UserInstitute> findAllByInstitute(Institute institute);

    // All teachers of institute
    List<UserInstitute> findAllByInstituteAndRole(Institute institute, Role role);

    // Prevent duplicate role assignment
    boolean existsByUserAndInstitute(User user, Institute institute);
}
