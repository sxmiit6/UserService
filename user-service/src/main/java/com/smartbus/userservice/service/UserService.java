package com.smartbus.userservice.service;

import com.smartbus.userservice.dto.ChangePasswordRequest;
import com.smartbus.userservice.dto.MessageResponse;
import com.smartbus.userservice.dto.UpdateProfileRequest;
import com.smartbus.userservice.dto.UserDto;
import com.smartbus.userservice.entity.User;
import com.smartbus.userservice.entity.UserStatus;
import com.smartbus.userservice.exception.ApiException;
import com.smartbus.userservice.repository.UserRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserDto getCurrentUser(String email) {
        return UserDto.from(findByEmailOrThrow(email));
    }

    @Transactional
    public UserDto updateProfile(String email, UpdateProfileRequest request) {
        User user = findByEmailOrThrow(email);
        user.setFullName(request.fullName().trim());
        user.setMobile(request.mobile().trim());
        return UserDto.from(userRepository.save(user));
    }

    @Transactional
    public MessageResponse changePassword(String email, ChangePasswordRequest request) {
        if (request.currentPassword().equals(request.newPassword())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from the current one."
            );
        }

        User user = findByEmailOrThrow(email);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        return new MessageResponse("Password updated successfully.");
    }

    @Transactional(readOnly = true)
    public List<UserDto> listAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(UserDto::from)
                .toList();
    }

    @Transactional
    public List<UserDto> toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        user.setStatus(
                user.getStatus() == UserStatus.ACTIVE ? UserStatus.INACTIVE : UserStatus.ACTIVE
        );
        userRepository.save(user);
        return listAllUsers();
    }

    private User findByEmailOrThrow(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
    }
}
