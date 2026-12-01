package com.course.calibration.service;

import com.course.calibration.common.Constants;
import com.course.calibration.dto.ReportVO;
import com.course.calibration.entity.Detector;
import com.course.calibration.entity.Experiment;
import com.course.calibration.entity.Report;
import com.course.calibration.exception.BusinessException;
import com.course.calibration.repository.ExperimentRepository;
import com.course.calibration.repository.ReportRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 检测报告业务服务：根据检测实验结果生成报告记录，并支持导出 PDF。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final DateTimeFormatter DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** 中文字体候选路径（Windows / Linux / macOS） */
    private static final List<String> FONT_PATHS = List.of(
            "C:/Windows/Fonts/simhei.ttf",
            "C:/Windows/Fonts/simsun.ttf",
            "C:/Windows/Fonts/simfang.ttf",
            "/usr/share/fonts/truetype/arphic/uming.ttc",
            "/System/Library/Fonts/STHeiti Light.ttc"
    );

    private final ExperimentRepository experimentRepository;
    private final ReportRepository reportRepository;

    /**
     * 查询（不存在则自动创建）检测报告。
     */
    @Transactional
    public ReportVO preview(Long experimentId) {
        Experiment experiment = getExperiment(experimentId);
        Report report = reportRepository.findByExperimentId(experimentId)
                .orElseGet(() -> createReport(experiment));
        return toVO(report, experiment);
    }

    /**
     * 生成检测报告 PDF。
     */
    @Transactional
    public byte[] generatePdf(Long experimentId) {
        ReportVO vo = preview(experimentId);
        return buildPdf(vo);
    }

    // ------------------------------------------------------------------
    // 报告记录与视图
    // ------------------------------------------------------------------

    private Report createReport(Experiment experiment) {
        Report report = new Report();
        report.setExperiment(experiment);
        report.setReportDate(LocalDateTime.now());
        report.setConclusion(conclusionOf(experiment));
        return reportRepository.save(report);
    }

    private String conclusionOf(Experiment experiment) {
        boolean pass = Constants.RESULT_PASS.equals(experiment.getResult());
        return pass
                ? "经检定，该设备实测数据在允许范围内，检定结果：合格。"
                : "经检定，该设备实测数据超出允许范围，检定结果：不合格。";
    }

    private ReportVO toVO(Report report, Experiment experiment) {
        Detector detector = experiment.getDetector();
        ReportVO vo = new ReportVO();
        vo.setReportId(report.getId());
        vo.setReportDate(report.getReportDate());
        vo.setConclusion(report.getConclusion());

        vo.setDetectorId(detector.getId());
        vo.setProductName(detector.getProductName());
        vo.setProductModel(detector.getProductModel());
        vo.setManufacturer(detector.getManufacturer());
        vo.setProductionDate(detector.getProductionDate());
        vo.setSendDate(detector.getSendDate());
        vo.setOrigin(detector.getOrigin());

        vo.setExperimentId(experiment.getId());
        vo.setInspectorName(experiment.getInspector().getName());
        vo.setExperimentDate(experiment.getExperimentDate());
        vo.setItem(experiment.getItem());
        vo.setGear(experiment.getGear());
        vo.setPercent(experiment.getPercent());
        vo.setDataLower(experiment.getDataLower());
        vo.setDataUpper(experiment.getDataUpper());
        vo.setMeasured(experiment.getMeasured());
        vo.setResult(experiment.getResult());
        return vo;
    }

    private Experiment getExperiment(Long experimentId) {
        return experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("检测实验不存在：" + experimentId));
    }

    // ------------------------------------------------------------------
    // PDF 生成
    // ------------------------------------------------------------------

    private byte[] buildPdf(ReportVO vo) {
        Document document = new Document(PageSize.A4, 64, 64, 56, 56);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            BaseFont baseFont = loadBaseFont();
            Font titleFont = new Font(baseFont, 18, Font.BOLD);
            Font headingFont = new Font(baseFont, 12, Font.BOLD);
            Font normalFont = new Font(baseFont, 10.5f, Font.NORMAL);
            Font labelFont = new Font(baseFont, 10.5f, Font.BOLD);

            // 标题
            Paragraph title = new Paragraph("互感器二次压降检测仪检定报告", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(18);
            document.add(title);

            // 报告编号与日期
            Paragraph meta = new Paragraph(
                    "报告编号：" + reportNo(vo.getReportId())
                            + "        报告日期：" + formatDateTime(vo.getReportDate()), normalFont);
            meta.setAlignment(Element.ALIGN_RIGHT);
            meta.setSpacingAfter(12);
            document.add(meta);

            // 一、被检设备信息
            document.add(sectionTitle("一、被检设备信息", headingFont));
            addInfoTable(document, labelFont, normalFont, new String[][]{
                    {"产品编号", nvl(vo.getDetectorId()), "产品名称", nvl(vo.getProductName())},
                    {"产品型号", nvl(vo.getProductModel()), "制造商", nvl(vo.getManufacturer())},
                    {"生产日期", formatDate(vo.getProductionDate()), "送检日期", formatDate(vo.getSendDate())},
                    {"产地", nvl(vo.getOrigin()), "", ""}
            });

            // 二、检测实验信息
            document.add(sectionTitle("二、检测实验信息", headingFont));
            addInfoTable(document, labelFont, normalFont, new String[][]{
                    {"实验编号", nvl(vo.getExperimentId()), "检测员", nvl(vo.getInspectorName())},
                    {"实验日期", formatDateTime(vo.getExperimentDate()), "实验项目", nvl(vo.getItem())},
                    {"档位", nvl(vo.getGear()), "百分比", nvl(vo.getPercent()) + "%"},
                    {"数据下限", nvl(vo.getDataLower()), "数据上限", nvl(vo.getDataUpper())},
                    {"实测数据", nvl(vo.getMeasured()), "判定结果", nvl(vo.getResult())}
            });

            // 三、检测结论
            document.add(sectionTitle("三、检测结论", headingFont));
            Paragraph conclusion = new Paragraph(nvl(vo.getConclusion()), normalFont);
            conclusion.setFirstLineIndent(21);
            conclusion.setLeading(20);
            conclusion.setSpacingAfter(8);
            document.add(conclusion);

            // 签字栏
            Paragraph sign = new Paragraph(
                    "\n\n检测员：____________        审核：____________        日期：____________", normalFont);
            sign.setSpacingBefore(24);
            document.add(sign);

            document.close();
        } catch (DocumentException e) {
            throw new BusinessException("生成报告 PDF 失败：" + e.getMessage());
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        return out.toByteArray();
    }

    private Paragraph sectionTitle(String text, Font font) {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setSpacingBefore(14);
        paragraph.setSpacingAfter(8);
        return paragraph;
    }

    private void addInfoTable(Document document, Font labelFont, Font valueFont, String[][] rows)
            throws DocumentException {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.1f, 2.2f, 1.1f, 2.2f});
        for (String[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                boolean isLabel = i % 2 == 0;
                PdfPCell cell = new PdfPCell(new Phrase(row[i], isLabel ? labelFont : valueFont));
                cell.setPadding(7);
                if (isLabel) {
                    cell.setBackgroundColor(new Color(242, 242, 242));
                }
                table.addCell(cell);
            }
        }
        document.add(table);
    }

    /**
     * 加载中文字体：依次尝试系统字体文件；都不可用时尝试 iText 内置 CJK 字体。
     */
    private BaseFont loadBaseFont() {
        for (String path : FONT_PATHS) {
            try {
                return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            } catch (Exception ignored) {
                // 尝试下一个候选字体
            }
        }
        try {
            return BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            log.error("加载中文字体失败", e);
            throw new BusinessException("未找到可用的中文字体，无法生成 PDF");
        }
    }

    private String reportNo(Long reportId) {
        return reportId == null ? "-" : String.format("R%06d", reportId);
    }

    private String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE_FORMAT);
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(DATETIME_FORMAT);
    }

    private String nvl(Object value) {
        if (value == null) {
            return "-";
        }
        String text = String.valueOf(value);
        return StringUtils.hasText(text) ? text : "-";
    }
}
