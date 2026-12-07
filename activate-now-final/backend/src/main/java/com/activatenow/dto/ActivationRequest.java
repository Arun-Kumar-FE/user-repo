package com.activatenow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Activation form payload. Keep the regexes in sync with the Angular validators (see AGENTS.md).
 * Never log instances of this record: it carries a PAN.
 */
public record ActivationRequest(
        @NotNull(message = "Student id is required")
        Long studentId,

        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must be at most 100 characters")
        String fullName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^\\+91\\d{10}$", message = "Phone must be +91 followed by 10 digits")
        String phone,

        @NotBlank(message = "Email is required")
        @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.com$",
                message = "Enter a valid email address ending in .com")
        String email,

        @NotBlank(message = "PAN is required")
        @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$", message = "PAN must look like ABCDE1234F")
        String pan) {

    @Override
    public String toString() {
        return "ActivationRequest[studentId=" + studentId + ", pan=***]";
    }
}
