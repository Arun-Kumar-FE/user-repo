package com.activatenow.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.activatenow.domain.ActivationStatus;
import com.activatenow.dto.ActivationResponse;
import com.activatenow.exception.ConflictException;
import com.activatenow.exception.ResourceNotFoundException;
import com.activatenow.service.ActivationService;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ActivationController.class)
class ActivationControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean ActivationService service;

    private static String body(String phone, String email, String pan) {
        return """
                {"studentId":1,"fullName":"Asha Verma","phone":"%s","email":"%s","pan":"%s"}
                """.formatted(phone, email, pan);
    }

    @Test
    void validRequestReturns201() throws Exception {
        when(service.activate(any())).thenReturn(new ActivationResponse(
                1L, ActivationStatus.ACTIVATED, "Activation successful", "ABCDE****F", Instant.now()));

        mvc.perform(post("/api/v1/activations").contentType(MediaType.APPLICATION_JSON)
                        .content(body("+919876543210", "asha@example.com", "ABCDE1234F")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVATED"))
                .andExpect(jsonPath("$.maskedPan").value("ABCDE****F"));
    }

    @Test
    void badPhoneReturns400WithFieldError() throws Exception {
        mvc.perform(post("/api/v1/activations").contentType(MediaType.APPLICATION_JSON)
                        .content(body("9876543210", "asha@example.com", "ABCDE1234F")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone").value("Phone must be +91 followed by 10 digits"));

        verifyNoInteractions(service);
    }

    @Test
    void badEmailReturns400WithFieldError() throws Exception {
        mvc.perform(post("/api/v1/activations").contentType(MediaType.APPLICATION_JSON)
                        .content(body("+919876543210", "asha@example.org", "ABCDE1234F")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/v1/activations").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed request"));
    }

    @Test
    void alreadyActivatedReturns409() throws Exception {
        when(service.activate(any())).thenThrow(new ConflictException("This student is already activated"));

        mvc.perform(post("/api/v1/activations").contentType(MediaType.APPLICATION_JSON)
                        .content(body("+919876543210", "asha@example.com", "ABCDE1234F")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("This student is already activated"));
    }

    @Test
    void unknownStudentReturns404() throws Exception {
        when(service.activate(any())).thenThrow(new ResourceNotFoundException("Student 1 not found"));

        mvc.perform(post("/api/v1/activations").contentType(MediaType.APPLICATION_JSON)
                        .content(body("+919876543210", "asha@example.com", "ABCDE1234F")))
                .andExpect(status().isNotFound());
    }
}
