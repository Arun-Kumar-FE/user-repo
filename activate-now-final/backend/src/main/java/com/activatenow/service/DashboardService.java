package com.activatenow.service;

import com.activatenow.domain.ActivationStatus;
import com.activatenow.domain.FeeSummary;
import com.activatenow.domain.School;
import com.activatenow.domain.Student;
import com.activatenow.dto.DashboardResponse;
import com.activatenow.dto.DashboardResponse.FeeDto;
import com.activatenow.dto.DashboardResponse.SchoolDto;
import com.activatenow.dto.DashboardResponse.StudentDto;
import com.activatenow.exception.ResourceNotFoundException;
import com.activatenow.repository.ActivationRepository;
import com.activatenow.repository.FeeSummaryRepository;
import com.activatenow.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final StudentRepository studentRepository;
    private final FeeSummaryRepository feeSummaryRepository;
    private final ActivationRepository activationRepository;

    public DashboardService(StudentRepository studentRepository,
                            FeeSummaryRepository feeSummaryRepository,
                            ActivationRepository activationRepository) {
        this.studentRepository = studentRepository;
        this.feeSummaryRepository = feeSummaryRepository;
        this.activationRepository = activationRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student " + studentId + " not found"));
        School school = student.getSchool();

        FeeDto fee = feeSummaryRepository.findByStudentId(studentId)
                .map(DashboardService::toFeeDto)
                .orElse(null);

        ActivationStatus status = activationRepository.existsByStudentId(studentId)
                ? ActivationStatus.ACTIVATED
                : ActivationStatus.NOT_ACTIVATED;

        return new DashboardResponse(
                new StudentDto(student.getId(), student.getFullName(), student.getGrade(), student.getAvatarUrl()),
                new SchoolDto(school.getId(), school.getName(), school.getLogoUrl()),
                fee,
                status);
    }

    private static FeeDto toFeeDto(FeeSummary f) {
        return new FeeDto(f.getAnnualFee(), f.getInterestRate(), f.getCurrency());
    }
}
