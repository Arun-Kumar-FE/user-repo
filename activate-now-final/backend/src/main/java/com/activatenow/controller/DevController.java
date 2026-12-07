package com.activatenow.controller;

import com.activatenow.repository.ActivationRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Dev-only helper so reviewers can re-run the activation flow. Not available without the `dev` profile. */
@Profile("dev")
@RestController
@RequestMapping("/api/v1/dev")
public class DevController {

    private final ActivationRepository activationRepository;

    public DevController(ActivationRepository activationRepository) {
        this.activationRepository = activationRepository;
    }

    @DeleteMapping("/activations/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void reset(@PathVariable Long studentId) {
        activationRepository.deleteByStudentId(studentId);
    }
}
