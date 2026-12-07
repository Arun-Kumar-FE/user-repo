package com.activatenow.service;

import com.activatenow.domain.Activation;
import com.activatenow.domain.ActivationStatus;
import com.activatenow.domain.Student;
import com.activatenow.dto.ActivationRequest;
import com.activatenow.dto.ActivationResponse;
import com.activatenow.dto.ActivationStatusResponse;
import com.activatenow.exception.ConflictException;
import com.activatenow.exception.ResourceNotFoundException;
import com.activatenow.repository.ActivationRepository;
import com.activatenow.repository.StudentRepository;
import java.time.Instant;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActivationService {

    private final StudentRepository studentRepository;
    private final ActivationRepository activationRepository;

    public ActivationService(StudentRepository studentRepository, ActivationRepository activationRepository) {
        this.studentRepository = studentRepository;
        this.activationRepository = activationRepository;
    }

    @Transactional
    public ActivationResponse activate(ActivationRequest request) {
        Long studentId = request.studentId();
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student " + studentId + " not found"));

        if (activationRepository.existsByStudentId(studentId)) {
            throw new ConflictException("This student is already activated");
        }

        Activation activation = new Activation(
                student,
                request.fullName().trim(),
                request.phone(),
                request.email().trim().toLowerCase(Locale.ROOT),
                request.pan(),
                ActivationStatus.ACTIVATED,
                Instant.now());

        try {
            activationRepository.saveAndFlush(activation);
        } catch (DataIntegrityViolationException e) {
            // Lost a race against a concurrent request; the UNIQUE(student_id) constraint caught it.
            throw new ConflictException("This student is already activated");
        }

        return new ActivationResponse(
                studentId,
                ActivationStatus.ACTIVATED,
                "Activation successful",
                maskPan(activation.getPan()),
                activation.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public ActivationStatusResponse getStatus(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student " + studentId + " not found");
        }
        ActivationStatus status = activationRepository.existsByStudentId(studentId)
                ? ActivationStatus.ACTIVATED
                : ActivationStatus.NOT_ACTIVATED;
        return new ActivationStatusResponse(studentId, status);
    }

    /** ABCDE1234F -> ABCDE****F */
    static String maskPan(String pan) {
        return pan.substring(0, 5) + "****" + pan.charAt(9);
    }
}
