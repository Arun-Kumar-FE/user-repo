package com.activatenow.dto;

import com.activatenow.domain.ActivationStatus;

public record ActivationStatusResponse(Long studentId, ActivationStatus status) {
}
