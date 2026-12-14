package com.smartbus.userservice.service;

import com.smartbus.userservice.dto.AuthResponse;
import com.smartbus.userservice.dto.ForgotPasswordRequest;
import com.smartbus.userservice.dto.LoginRequest;
import com.smartbus.userservice.dto.MessageResponse;
import com.smartbus.userservice.dto.RegisterRequest;
import com.smartbus.userservice.dto.UserDto;
import com.smartbus.userservice.entity.Role;
import com.smartbus.userservice.entity.User;
import com.smartbus.userservice.entity.UserStatus;
import com.smartbus.userservice.exception.ApiException;
import com.smartbus.userservice.repository.UserRepository;
import com.smartbus.userservice.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password."
                ));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "This account has been deactivated. Contact support."
            );
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, UserDto.from(user));
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists."
            );
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setMobile(request.mobile().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, UserDto.from(saved));
    }

    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.email().trim().toLowerCase();
        return new MessageResponse("A password reset link has been sent to " + email + ".");
    }
}
