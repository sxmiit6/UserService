package com.smartbus.userservice.dto;

import com.smartbus.userservice.entity.Role;
import com.smartbus.userservice.entity.User;
import com.smartbus.userservice.entity.UserStatus;
import java.time.LocalDate;

public record UserDto(
        Long id,
        String fullName,
        String email,
        String mobile,
        Role role,
        UserStatus status,
        LocalDate createdAt
) {
    public static UserDto from(User user) {
        return new UserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobile(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
