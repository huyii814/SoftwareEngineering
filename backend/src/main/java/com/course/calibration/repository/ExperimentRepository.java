package com.course.calibration.repository;

import com.course.calibration.entity.Experiment;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 检测实验数据访问接口。
 */
public interface ExperimentRepository extends JpaRepository<Experiment, Long> {
}
