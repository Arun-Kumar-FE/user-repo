package com.activatenow.repository;

import com.activatenow.domain.FeeSummary;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeeSummaryRepository extends JpaRepository<FeeSummary, Long> {

    Optional<FeeSummary> findByStudentId(Long studentId);
}
