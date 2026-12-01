package com.course.calibration.repository;

import com.course.calibration.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 检测报告数据访问接口。
 */
public interface ReportRepository extends JpaRepository<Report, Long> {
}
