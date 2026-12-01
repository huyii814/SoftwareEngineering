package com.course.calibration.repository;

import com.course.calibration.entity.Experiment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 检测实验数据访问接口。
 */
public interface ExperimentRepository extends JpaRepository<Experiment, Long>, JpaSpecificationExecutor<Experiment> {

    /** 统计某设备下的实验数量 */
    long countByDetectorId(Long detectorId);

    /** 统计某检测员的实验数量 */
    long countByInspectorId(Long inspectorId);
}
