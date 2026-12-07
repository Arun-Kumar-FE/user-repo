package com.activatenow.repository;

import com.activatenow.domain.Activation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivationRepository extends JpaRepository<Activation, Long> {

    boolean existsByStudentId(Long studentId);

    long deleteByStudentId(Long studentId);
}
