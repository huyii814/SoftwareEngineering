package com.course.calibration.repository;

import com.course.calibration.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 检测报告数据访问接口。
 */
public interface ReportRepository extends JpaRepository<Report, Long> {

    /** 根据实验编号查询报告 */
    Optional<Report> findByExperimentId(Long experimentId);

    /** 根据实验编号删除报告 */
    void deleteByExperimentId(Long experimentId);
}
