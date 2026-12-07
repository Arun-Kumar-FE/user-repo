package com.activatenow.dto;

import com.activatenow.domain.ActivationStatus;
import java.math.BigDecimal;

public record DashboardResponse(
        StudentDto student,
        SchoolDto school,
        FeeDto fee,
        ActivationStatus activationStatus) {

    public record StudentDto(Long id, String fullName, String grade, String avatarUrl) {
    }

    public record SchoolDto(Long id, String name, String logoUrl) {
    }

    /** Fee widget: "Annual Fee" amount and the interest rate shown as "0% Interest". */
    public record FeeDto(BigDecimal annualFee, BigDecimal interestRate, String currency) {
    }
}
