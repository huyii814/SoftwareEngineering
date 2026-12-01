package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.InspectorRequest;
import com.course.calibration.entity.Inspector;
import com.course.calibration.service.InspectorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 检测员接口。
 */
@RestController
@RequestMapping("/api/inspectors")
@RequiredArgsConstructor
public class InspectorController {

    private final InspectorService inspectorService;

    /** 新增检测员 */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody InspectorRequest request) {
        return Result.success(inspectorService.create(request));
    }

    /** 查询全部检测员 */
    @GetMapping
    public Result<List<Inspector>> list() {
        return Result.success(inspectorService.listAll());
    }
}
