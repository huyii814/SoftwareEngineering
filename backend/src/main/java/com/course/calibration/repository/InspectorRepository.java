package com.course.calibration.repository;

import com.course.calibration.entity.Inspector;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 检测员数据访问接口。
 */
public interface InspectorRepository extends JpaRepository<Inspector, Long> {
}
