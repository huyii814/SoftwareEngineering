package com.course.calibration.repository;

import com.course.calibration.entity.Inspector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InspectorRepository extends JpaRepository<Inspector, Long>, JpaSpecificationExecutor<Inspector> {
}
