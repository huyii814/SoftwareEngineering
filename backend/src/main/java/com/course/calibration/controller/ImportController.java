package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.ImportResultVO;
import com.course.calibration.service.ImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

/**
 * 批量导入接口。
 */
@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {

    private final ImportService importService;

    /**
     * 批量导入。
     *
     * @param type detector / inspector / experiment
     * @param file CSV 或 Excel 文件
     */
    @PostMapping("/{type}")
    public Result<ImportResultVO> importData(@PathVariable String type, @RequestParam("file") MultipartFile file) {
        return Result.success(importService.importData(type, file));
    }

    /** 下载导入模板（CSV） */
    @GetMapping("/templates/{type}")
    public ResponseEntity<byte[]> template(@PathVariable String type) {
        byte[] content = importService.template(type).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + type + "-template.csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(content);
    }
}
