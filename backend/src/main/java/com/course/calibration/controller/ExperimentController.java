package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.ExperimentRequest;
import com.course.calibration.service.ExperimentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
