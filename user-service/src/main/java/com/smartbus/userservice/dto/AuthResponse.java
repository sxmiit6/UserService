package com.smartbus.userservice.dto;

public record AuthResponse(
        String token,
        UserDto user
) {}
