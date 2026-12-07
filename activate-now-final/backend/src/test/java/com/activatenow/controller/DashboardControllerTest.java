package com.activatenow.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.activatenow.domain.ActivationStatus;
import com.activatenow.dto.DashboardResponse;
import com.activatenow.dto.DashboardResponse.FeeDto;
import com.activatenow.dto.DashboardResponse.SchoolDto;
import com.activatenow.dto.DashboardResponse.StudentDto;
import com.activatenow.exception.ResourceNotFoundException;
import com.activatenow.service.DashboardService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean DashboardService service;

    @Test
    void returnsDashboardForDefaultStudent() throws Exception {
        when(service.getDashboard(1L)).thenReturn(new DashboardResponse(
                new StudentDto(1L, "Jessica John Jones", "FS1 Acacia", null),
                new SchoolDto(1L, "Greenfield International School", null),
                new FeeDto(new BigDecimal("340000.00"), new BigDecimal("0.00"), "INR"),
                ActivationStatus.NOT_ACTIVATED));

        mvc.perform(get("/api/v1/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.fullName").value("Jessica John Jones"))
                .andExpect(jsonPath("$.student.grade").value("FS1 Acacia"))
                .andExpect(jsonPath("$.school.name").value("Greenfield International School"))
                .andExpect(jsonPath("$.fee.annualFee").value(340000.00))
                .andExpect(jsonPath("$.fee.interestRate").value(0.00))
                .andExpect(jsonPath("$.activationStatus").value("NOT_ACTIVATED"));
    }

    @Test
    void unknownStudentReturns404() throws Exception {
        when(service.getDashboard(99L)).thenThrow(new ResourceNotFoundException("Student 99 not found"));

        mvc.perform(get("/api/v1/dashboard").param("studentId", "99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student 99 not found"));
    }

    @Test
    void nonNumericStudentIdReturns400() throws Exception {
        mvc.perform(get("/api/v1/dashboard").param("studentId", "abc"))
                .andExpect(status().isBadRequest());
    }
}
