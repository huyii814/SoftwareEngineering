package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.InspectorRequest;
import com.course.calibration.dto.PageResult;
import com.course.calibration.entity.Inspector;
import com.course.calibration.service.InspectorService;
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

@RestController
@RequestMapping("/api/inspectors")
@RequiredArgsConstructor
public class InspectorController {

    private final InspectorService inspectorService;

    @PostMapping
    public Result<Long> create(@Valid @RequestBody InspectorRequest request) {
        return Result.success(inspectorService.create(request));
    }

    /** 鍒嗛〉鏌ヨ妫€娴嬪憳 */
    @GetMapping("/page")
    public Result<PageResult<Inspector>> page(@RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "15") int size) {
        return Result.success(inspectorService.page(keyword, page, size));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody InspectorRequest request) {
        inspectorService.update(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        inspectorService.delete(id);
        return Result.success();
    }

    @GetMapping
    public Result<List<Inspector>> list() {
        return Result.success(inspectorService.listAll());
    }
}

