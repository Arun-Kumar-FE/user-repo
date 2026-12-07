package com.activatenow.controller;

import com.activatenow.dto.ActivationRequest;
import com.activatenow.dto.ActivationResponse;
import com.activatenow.dto.ActivationStatusResponse;
import com.activatenow.service.ActivationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/activations")
public class ActivationController {

    private final ActivationService activationService;

    public ActivationController(ActivationService activationService) {
        this.activationService = activationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActivationResponse activate(@Valid @RequestBody ActivationRequest request) {
        return activationService.activate(request);
    }

    @GetMapping("/{studentId}")
    public ActivationStatusResponse status(@PathVariable Long studentId) {
        return activationService.getStatus(studentId);
    }
}
