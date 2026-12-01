package com.course.calibration.repository;

import com.course.calibration.entity.Experiment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 检测实验数据访问接口。
 */
public interface ExperimentRepository extends JpaRepository<Experiment, Long>, JpaSpecificationExecutor<Experiment> {

    /** 统计某设备下的实验数量 */
    long countByDetectorId(Long detectorId);

    /** 统计某检测员的实验数量 */
    long countByInspectorId(Long inspectorId);

    /** 按判定结果统计数量 */
    long countByResult(String result);

    /** 统计时间区间内的实验数量 */
    long countByExperimentDateGreaterThanEqualAndExperimentDateLessThan(LocalDateTime from, LocalDateTime to);

    /**
     * 按天统计检测数量（按时间段）。
     *
     * @return 每行：[年, 月, 日, 数量]
     */
    @Query("""
            select year(e.experimentDate), month(e.experimentDate), day(e.experimentDate), count(e)
            from Experiment e
            where e.experimentDate >= :from and e.experimentDate < :to
            group by year(e.experimentDate), month(e.experimentDate), day(e.experimentDate)
            order by year(e.experimentDate), month(e.experimentDate), day(e.experimentDate)
            """)
    List<Object[]> countGroupByDay(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /**
     * 按月统计检测工作量（按时间段）。
     *
     * @return 每行：[年, 月, 数量]
     */
    @Query("""
            select year(e.experimentDate), month(e.experimentDate), count(e)
            from Experiment e
            where e.experimentDate >= :from and e.experimentDate < :to
            group by year(e.experimentDate), month(e.experimentDate)
            order by year(e.experimentDate), month(e.experimentDate)
            """)
    List<Object[]> countGroupByMonth(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /**
     * 按厂商统计合格率（联表 experiment join detector）。
     *
     * @return 每行：[厂商, 总数, 合格数]
     */
    @Query("""
            select d.manufacturer, count(e), sum(case when e.result = :passResult then 1 else 0 end)
            from Experiment e join e.detector d
            where e.experimentDate >= :from and e.experimentDate < :to
            group by d.manufacturer
            order by count(e) desc
            """)
    List<Object[]> statGroupByManufacturer(@Param("passResult") String passResult,
                                           @Param("from") LocalDateTime from,
                                           @Param("to") LocalDateTime to);
}
