package com.activatenow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.activatenow.domain.Activation;
import com.activatenow.domain.ActivationStatus;
import com.activatenow.domain.Student;
import com.activatenow.dto.ActivationRequest;
import com.activatenow.dto.ActivationResponse;
import com.activatenow.exception.ConflictException;
import com.activatenow.exception.ResourceNotFoundException;
import com.activatenow.repository.ActivationRepository;
import com.activatenow.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class ActivationServiceTest {

    @Mock StudentRepository studentRepository;
    @Mock ActivationRepository activationRepository;
    @Mock Student student;
    @InjectMocks ActivationService service;

    private final ActivationRequest request =
            new ActivationRequest(1L, "  Asha Verma ", "+919876543210", " Asha@Example.com ", "ABCDE1234F");

    @Test
    void activatesAndMasksPan() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(activationRepository.existsByStudentId(1L)).thenReturn(false);

        // Email is validated before trimming, so use a clean one for the service-level assertion.
        var clean = new ActivationRequest(1L, "  Asha Verma ", "+919876543210", "Asha@Example.com", "ABCDE1234F");
        ActivationResponse response = service.activate(clean);

        assertThat(response.status()).isEqualTo(ActivationStatus.ACTIVATED);
        assertThat(response.maskedPan()).isEqualTo("ABCDE****F");
        assertThat(response.activatedAt()).isNotNull();

        ArgumentCaptor<Activation> saved = ArgumentCaptor.forClass(Activation.class);
        verify(activationRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getFullName()).isEqualTo("Asha Verma");
        assertThat(saved.getValue().getEmail()).isEqualTo("asha@example.com");
        assertThat(saved.getValue().getStatus()).isEqualTo(ActivationStatus.ACTIVATED);
    }

    @Test
    void unknownStudentIsNotFound() {
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.activate(request)).isInstanceOf(ResourceNotFoundException.class);
        verify(activationRepository, never()).saveAndFlush(any());
    }

    @Test
    void alreadyActivatedIsConflict() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(activationRepository.existsByStudentId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.activate(request)).isInstanceOf(ConflictException.class);
        verify(activationRepository, never()).saveAndFlush(any());
    }

    @Test
    void concurrentDuplicateBecomesConflict() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(activationRepository.existsByStudentId(1L)).thenReturn(false);
        when(activationRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("dup"));

        assertThatThrownBy(() -> service.activate(request)).isInstanceOf(ConflictException.class);
    }

    @Test
    void statusForUnknownStudentIsNotFound() {
        when(studentRepository.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> service.getStatus(9L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void statusReflectsActivation() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        when(activationRepository.existsByStudentId(1L)).thenReturn(true);

        assertThat(service.getStatus(1L).status()).isEqualTo(ActivationStatus.ACTIVATED);
    }
}
