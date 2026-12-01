package com.course.calibration.repository;

import com.course.calibration.entity.Detector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 检测仪表数据访问接口。
 */
public interface DetectorRepository extends JpaRepository<Detector, Long>, JpaSpecificationExecutor<Detector> {
}
