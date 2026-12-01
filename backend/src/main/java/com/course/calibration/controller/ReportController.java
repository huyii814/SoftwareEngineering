package com.course.calibration.controller;

import com.course.calibration.common.Result;
import com.course.calibration.dto.ReportVO;
import com.course.calibration.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 检测报告接口。
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /** 查询检测报告信息（不存在则自动创建报告记录） */
    @GetMapping("/preview/{experimentId}")
    public Result<ReportVO> preview(@PathVariable Long experimentId) {
        return Result.success(reportService.preview(experimentId));
    }

    /**
     * 导出检测报告 PDF。
     *
     * @param inline true 时浏览器内联预览（可打印），false 时作为附件下载
     */
    @GetMapping("/{experimentId}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long experimentId,
                                      @RequestParam(defaultValue = "false") boolean inline) {
        byte[] content = reportService.generatePdf(experimentId);
        String filename = "report-" + experimentId + ".pdf";
        ContentDisposition disposition = inline
                ? ContentDisposition.inline().filename(filename).build()
                : ContentDisposition.attachment().filename(filename).build();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(disposition);
        headers.setContentType(MediaType.APPLICATION_PDF);
        return ResponseEntity.ok().headers(headers).body(content);
    }
}
