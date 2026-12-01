package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.CountPoint;
import com.course.calibration.dto.ManufacturerRateVO;
import com.course.calibration.dto.SummaryVO;
import com.course.calibration.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计接口。
 */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    /** 概览统计 */
    @GetMapping("/summary")
    public Result<SummaryVO> summary() {
        return Result.success(statisticsService.summary());
    }

    /** 按天统计检测数量 */
    @GetMapping("/daily")
    public Result<List<CountPoint>> daily(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return Result.success(statisticsService.daily(dateFrom, dateTo));
    }

    /** 按月统计检测工作量 */
    @GetMapping("/monthly")
    public Result<List<CountPoint>> monthly(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return Result.success(statisticsService.monthly(dateFrom, dateTo));
    }

    /** 按厂商统计合格率 */
    @GetMapping("/manufacturer")
    public Result<List<ManufacturerRateVO>> manufacturer(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return Result.success(statisticsService.manufacturerRate(dateFrom, dateTo));
    }
}
