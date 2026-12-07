package com.activatenow.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ActivationRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private static Set<String> invalidFields(ActivationRequest r) {
        return validator.validate(r).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private static ActivationRequest valid() {
        return new ActivationRequest(1L, "Asha Verma", "+919876543210", "asha@example.com", "ABCDE1234F");
    }

    @Test
    void validRequestHasNoViolations() {
        assertThat(invalidFields(valid())).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"9876543210", "+91987654321", "+9198765432100", "+449876543210", "+91 9876543210", "+91abcdefghij", ""})
    void rejectsBadPhones(String phone) {
        var r = new ActivationRequest(1L, "Asha", phone, "a@b.com", "ABCDE1234F");
        assertThat(invalidFields(r)).contains("phone");
    }

    @ParameterizedTest
    @ValueSource(strings = {"asha", "asha@", "asha@example", "asha@example.org", "@example.com", "asha example@x.com", ""})
    void rejectsBadEmails(String email) {
        var r = new ActivationRequest(1L, "Asha", "+919876543210", email, "ABCDE1234F");
        assertThat(invalidFields(r)).contains("email");
    }

    @ParameterizedTest
    @ValueSource(strings = {"abcde1234f", "ABCD1234F", "ABCDE12345", "ABCDE1234FF", ""})
    void rejectsBadPans(String pan) {
        var r = new ActivationRequest(1L, "Asha", "+919876543210", "a@b.com", pan);
        assertThat(invalidFields(r)).contains("pan");
    }

    @Test
    void rejectsMissingNameAndStudentId() {
        var r = new ActivationRequest(null, " ", "+919876543210", "a@b.com", "ABCDE1234F");
        assertThat(invalidFields(r)).containsExactlyInAnyOrder("studentId", "fullName");
    }

    @Test
    void toStringDoesNotLeakPan() {
        assertThat(valid().toString()).doesNotContain("ABCDE1234F");
    }
}
