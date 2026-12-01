package com.course.calibration.service;

import com.course.calibration.common.Constants;
import com.course.calibration.dto.CountPoint;
import com.course.calibration.dto.ManufacturerRateVO;
import com.course.calibration.dto.SummaryVO;
import com.course.calibration.repository.DetectorRepository;
import com.course.calibration.repository.ExperimentRepository;
import com.course.calibration.repository.InspectorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 统计业务服务：按时间段统计检测数量、按厂商统计合格率、按月统计工作量。
 */
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private static final LocalDateTime MIN_TIME = LocalDate.of(2000, 1, 1).atStartOfDay();
    private static final int PERCENT = 100;

    private final ExperimentRepository experimentRepository;
    private final DetectorRepository detectorRepository;
    private final InspectorRepository inspectorRepository;

    /**
     * 概览统计。
     */
    @Transactional(readOnly = true)
    public SummaryVO summary() {
        SummaryVO vo = new SummaryVO();
        vo.setDetectorCount(detectorRepository.count());
        vo.setInspectorCount(inspectorRepository.count());
        long experimentCount = experimentRepository.count();
        long passCount = experimentRepository.countByResult(Constants.RESULT_PASS);
        vo.setExperimentCount(experimentCount);
        vo.setPassCount(passCount);
        vo.setPassRate(rate(passCount, experimentCount));

        LocalDate today = LocalDate.now();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();
        vo.setCurrentMonthCount(experimentRepository
                .countByExperimentDateGreaterThanEqualAndExperimentDateLessThan(monthStart, monthStart.plusMonths(1)));

        LocalDateTime last30Start = today.minusDays(30).atStartOfDay();
        vo.setLast30DaysCount(experimentRepository
                .countByExperimentDateGreaterThanEqualAndExperimentDateLessThan(last30Start, today.plusDays(1).atStartOfDay()));
        return vo;
    }

    /**
     * 按天统计检测数量。
     */
    @Transactional(readOnly = true)
    public List<CountPoint> daily(LocalDate dateFrom, LocalDate dateTo) {
        List<CountPoint> points = new ArrayList<>();
        for (Object[] row : experimentRepository.countGroupByDay(startTime(dateFrom), endTime(dateTo))) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            int day = ((Number) row[2]).intValue();
            long count = ((Number) row[3]).longValue();
            points.add(new CountPoint(String.format("%d-%02d-%02d", year, month, day), count));
        }
        return points;
    }

    /**
     * 按月统计检测工作量。
     */
    @Transactional(readOnly = true)
    public List<CountPoint> monthly(LocalDate dateFrom, LocalDate dateTo) {
        List<CountPoint> points = new ArrayList<>();
        for (Object[] row : experimentRepository.countGroupByMonth(startTime(dateFrom), endTime(dateTo))) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            long count = ((Number) row[2]).longValue();
            points.add(new CountPoint(String.format("%d-%02d", year, month), count));
        }
        return points;
    }

    /**
     * 按厂商统计合格率（联表查询）。
     */
    @Transactional(readOnly = true)
    public List<ManufacturerRateVO> manufacturerRate(LocalDate dateFrom, LocalDate dateTo) {
        List<ManufacturerRateVO> results = new ArrayList<>();
        for (Object[] row : experimentRepository.statGroupByManufacturer(
                Constants.RESULT_PASS, startTime(dateFrom), endTime(dateTo))) {
            ManufacturerRateVO vo = new ManufacturerRateVO();
            vo.setManufacturer((String) row[0]);
            vo.setTotal(((Number) row[1]).longValue());
            vo.setPassCount(row[2] == null ? 0 : ((Number) row[2]).longValue());
            vo.setPassRate(rate(vo.getPassCount(), vo.getTotal()));
            results.add(vo);
        }
        return results;
    }

    private LocalDateTime startTime(LocalDate dateFrom) {
        return dateFrom == null ? MIN_TIME : dateFrom.atStartOfDay();
    }

    private LocalDateTime endTime(LocalDate dateTo) {
        return dateTo == null
                ? LocalDate.now().plusYears(1).atStartOfDay()
                : dateTo.plusDays(1).atStartOfDay();
    }

    /**
     * 计算百分比，保留两位小数。
     */
    private double rate(long numerator, long denominator) {
        if (denominator == 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(numerator * 100.0 / denominator)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
