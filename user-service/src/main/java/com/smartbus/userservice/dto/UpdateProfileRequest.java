package com.smartbus.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Full name is required.")
        @Size(max = 100, message = "Full name must be at most 100 characters.")
        String fullName,

        @NotBlank(message = "Mobile number is required.")
        @Pattern(regexp = "^\\d{10}$", message = "Enter a valid 10 digit mobile number.")
        String mobile
) {}
