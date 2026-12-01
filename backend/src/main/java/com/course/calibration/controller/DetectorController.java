package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.DetectorRequest;
import com.course.calibration.entity.Detector;
import com.course.calibration.service.DetectorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 检测仪表接口。
 */
@RestController
@RequestMapping("/api/detectors")
@RequiredArgsConstructor
public class DetectorController {

    private final DetectorService detectorService;

    /** 新增检测仪表 */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody DetectorRequest request) {
        return Result.success(detectorService.create(request));
    }

    /** 查询全部检测仪表 */
    @GetMapping
    public Result<List<Detector>> list() {
        return Result.success(detectorService.listAll());
    }
}
