package com.course.calibration.config;

import com.course.calibration.common.Constants;
import com.course.calibration.entity.Detector;
import com.course.calibration.entity.Experiment;
import com.course.calibration.entity.Inspector;
import com.course.calibration.entity.Report;
import com.course.calibration.repository.DetectorRepository;
import com.course.calibration.repository.ExperimentRepository;
import com.course.calibration.repository.InspectorRepository;
import com.course.calibration.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 样例数据初始化器：当数据库为空时，插入演示用的样例数据，
 * 覆盖多个厂商、多个月份、合格与不合格结果，便于演示查询统计功能。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DetectorRepository detectorRepository;
    private final InspectorRepository inspectorRepository;
    private final ExperimentRepository experimentRepository;
    private final ReportRepository reportRepository;

    @Override
    public void run(String... args) {
        if (experimentRepository.count() > 0) {
            return;
        }
        log.info("初始化样例数据...");

        Inspector inspector1 = new Inspector();
        inspector1.setName("张伟");
        inspector1.setDepartment("计量检测中心");
        inspector1.setPhone("13800000001");
        Inspector inspector2 = new Inspector();
        inspector2.setName("李娜");
        inspector2.setDepartment("计量检测中心");
        inspector2.setPhone("13800000002");
        inspectorRepository.saveAll(List.of(inspector1, inspector2));

        Detector detector1 = new Detector();
        detector1.setProductName("二次压降检测仪");
        detector1.setProductModel("YD-100");
        detector1.setManufacturer("华仪电气");
        detector1.setProductionDate(LocalDate.of(2025, 3, 10));
        detector1.setSendDate(LocalDate.of(2026, 10, 5));
        detector1.setOrigin("上海");
        Detector detector2 = new Detector();
        detector2.setProductName("二次压降检测仪");
        detector2.setProductModel("YD-200");
        detector2.setManufacturer("华仪电气");
        detector2.setProductionDate(LocalDate.of(2025, 6, 20));
        detector2.setSendDate(LocalDate.of(2026, 10, 12));
        detector2.setOrigin("上海");
        Detector detector3 = new Detector();
        detector3.setProductName("二次压降检测仪");
        detector3.setProductModel("BK-100");
        detector3.setManufacturer("北科仪器");
        detector3.setProductionDate(LocalDate.of(2025, 9, 1));
        detector3.setSendDate(LocalDate.of(2026, 11, 8));
        detector3.setOrigin("北京");
        detectorRepository.saveAll(List.of(detector1, detector2, detector3));

        experimentRepository.saveAll(List.of(
                experiment(detector1, inspector1, LocalDateTime.of(2026, 10, 6, 9, 0), "PT1", "100V", "20", "19.6", "20.4", "20", "合格"),
                experiment(detector1, inspector1, LocalDateTime.of(2026, 10, 6, 9, 20), "CT1", "5A", "5", "4.90", "5.1", "4.99", "合格"),
                experiment(detector2, inspector1, LocalDateTime.of(2026, 10, 13, 10, 0), "PT2", "100V", "100", "98.0", "102.0", "100", "合格"),
                experiment(detector2, inspector2, LocalDateTime.of(2026, 10, 13, 10, 30), "CT2", "5A", "100", "98.0", "102.0", "103", "不合格"),
                experiment(detector3, inspector2, LocalDateTime.of(2026, 11, 9, 14, 0), "PT1", "100V", "20", "19.6", "20.4", "19.8", "合格"),
                experiment(detector3, inspector2, LocalDateTime.of(2026, 11, 9, 14, 30), "CT1", "5A", "5", "4.90", "5.1", "5.3", "不合格"),
                experiment(detector1, inspector1, LocalDateTime.of(2026, 11, 20, 8, 30), "PT1", "100V", "20", "19.6", "20.4", "20.1", "合格"),
                experiment(detector2, inspector2, LocalDateTime.of(2026, 11, 21, 15, 0), "PT2", "100V", "100", "98.0", "102.0", "99", "合格")
        ));

        List<Experiment> experiments = experimentRepository.findAll();
        for (Experiment exp : experiments) {
            Report report = new Report();
            report.setExperiment(exp);
            report.setReportDate(exp.getExperimentDate().plusHours(2));
            report.setConclusion(conclusionOf(exp));
            reportRepository.save(report);
        }
        log.info("样例数据初始化完成，共 {} 条实验记录", experiments.size());
    }

    /** 根据判定结果生成检测结论文字 */
    private String conclusionOf(Experiment experiment) {
        boolean pass = Constants.RESULT_PASS.equals(experiment.getResult());
        return pass
                ? "经检定，该设备实测数据在允许范围内，检定结果：合格。"
                : "经检定，该设备实测数据超出允许范围，检定结果：不合格。";
    }

    private Experiment experiment(Detector detector, Inspector inspector, LocalDateTime date, String item,
                                  String gear, String percent, String lower, String upper, String measured, String result) {
        Experiment e = new Experiment();
        e.setDetector(detector);
        e.setInspector(inspector);
        e.setExperimentDate(date);
        e.setItem(item);
        e.setGear(gear);
        e.setPercent(new BigDecimal(percent));
        e.setDataLower(new BigDecimal(lower));
        e.setDataUpper(new BigDecimal(upper));
        e.setMeasured(new BigDecimal(measured));
        e.setResult(result);
        return e;
    }
}
