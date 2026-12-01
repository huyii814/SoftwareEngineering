package com.course.calibration.repository;

import com.course.calibration.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {

    Optional<Report> findByExperimentId(Long experimentId);

    void deleteByExperimentId(Long experimentId);
}
