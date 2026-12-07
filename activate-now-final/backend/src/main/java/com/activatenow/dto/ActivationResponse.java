package com.activatenow.dto;

import com.activatenow.domain.ActivationStatus;
import java.time.Instant;

public record ActivationResponse(
        Long studentId,
        ActivationStatus status,
        String message,
        String maskedPan,
        Instant activatedAt) {
}
