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

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/preview/{experimentId}")
    public Result<ReportVO> preview(@PathVariable Long experimentId) {
        return Result.success(reportService.preview(experimentId));
    }

    /**
     * 导出检测报告 PDF。
     * <p>不设置 Content-Disposition: attachment，否则浏览器会把 fetch 的响应体拦成下载，
     * 前端拿到的内容为空；文件名由前端通过 Blob 下载时指定。</p>
     *
     * @param inline true 时返回 inline 头，便于浏览器直接内联展示
     */
    @GetMapping("/{experimentId}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long experimentId,
                                      @RequestParam(defaultValue = "false") boolean inline) {
        byte[] content = reportService.generatePdf(experimentId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        if (inline) {
            headers.setContentDisposition(ContentDisposition.inline()
                    .filename("report-" + experimentId + ".pdf").build());
        }
        return ResponseEntity.ok().headers(headers).body(content);
    }
}
