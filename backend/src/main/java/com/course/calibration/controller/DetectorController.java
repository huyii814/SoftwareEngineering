package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.DetectorRequest;
import com.course.calibration.dto.PageResult;
import com.course.calibration.entity.Detector;
import com.course.calibration.service.DetectorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    /** 分页查询检测仪表 */
    @GetMapping("/page")
    public Result<PageResult<Detector>> page(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String manufacturer,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return Result.success(detectorService.page(keyword, manufacturer, page, size));
    }

    /** 修改检测仪表 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DetectorRequest request) {
        detectorService.update(id, request);
        return Result.success();
    }

    /** 删除检测仪表 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        detectorService.delete(id);
        return Result.success();
    }

    /** 查询全部检测仪表 */
    @GetMapping
    public Result<List<Detector>> list() {
        return Result.success(detectorService.listAll());
    }
}
