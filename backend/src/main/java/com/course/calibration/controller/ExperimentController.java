package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.ExperimentRequest;
import com.course.calibration.dto.ExperimentVO;
import com.course.calibration.dto.PageResult;
import com.course.calibration.service.ExperimentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 检测实验接口。
 */
@RestController
@RequestMapping("/api/experiments")
@RequiredArgsConstructor
public class ExperimentController {

    private final ExperimentService experimentService;

    /** 新增检测实验 */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ExperimentRequest request) {
        return Result.success(experimentService.create(request));
    }

    /** 分页查询检测实验 */
    @GetMapping("/page")
    public Result<PageResult<ExperimentVO>> page(
            @RequestParam(required = false) Long detectorId,
            @RequestParam(required = false) String item,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) String manufacturer,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(experimentService.page(detectorId, item, result, manufacturer,
                dateFrom, dateTo, page, size));
    }

    /** 查询检测实验详情 */
    @GetMapping("/{id}")
    public Result<ExperimentVO> get(@PathVariable Long id) {
        return Result.success(experimentService.get(id));
    }

    /** 修改检测实验 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ExperimentRequest request) {
        experimentService.update(id, request);
        return Result.success();
    }

    /** 删除检测实验 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        experimentService.delete(id);
        return Result.success();
    }
}
