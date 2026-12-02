package com.course.calibration.service;

import com.course.calibration.common.AutoIncrementReset;
import com.course.calibration.common.Constants;
import com.course.calibration.dto.ExperimentRequest;
import com.course.calibration.dto.ExperimentVO;
import com.course.calibration.dto.PageResult;
import com.course.calibration.entity.Detector;
import com.course.calibration.entity.Experiment;
import com.course.calibration.entity.Inspector;
import com.course.calibration.exception.BusinessException;
import com.course.calibration.repository.DetectorRepository;
import com.course.calibration.repository.ExperimentRepository;
import com.course.calibration.repository.InspectorRepository;
import com.course.calibration.repository.ReportRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExperimentService {

    private final ExperimentRepository experimentRepository;
    private final DetectorRepository detectorRepository;
    private final InspectorRepository inspectorRepository;
    private final ReportRepository reportRepository;
    private final JdbcTemplate jdbcTemplate;

    /**
     * 新增检测实验。判定结果留空时，根据实测数据是否落在[数据下限,数据上限]内自动判定。
     */
    @Transactional
    public Long create(ExperimentRequest request) {
        Detector detector = getDetector(request.getDetectorId());
        Inspector inspector = getInspector(request.getInspectorId());

        Experiment experiment = new Experiment();
        experiment.setDetector(detector);
        experiment.setInspector(inspector);
        applyRequest(experiment, request);
        return experimentRepository.save(experiment).getId();
    }

    /**
     * 分页查询检测实验（设备、项目、判定、厂商、日期组合筛选，厂商条件联表 detector）。
     */
    @Transactional(readOnly = true)
    public PageResult<ExperimentVO> page(Long detectorId, String item, String result, String manufacturer,
                                         LocalDate dateFrom, LocalDate dateTo, int page, int size) {
        Specification<Experiment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (detectorId != null) {
                predicates.add(cb.equal(root.get("detector").get("id"), detectorId));
            }
            if (StringUtils.hasText(manufacturer)) {
                predicates.add(cb.like(root.get("detector").get("manufacturer"),
                        "%" + manufacturer.trim() + "%"));
            }
            if (StringUtils.hasText(item)) {
                predicates.add(cb.equal(root.get("item"), item));
            }
            if (StringUtils.hasText(result)) {
                predicates.add(cb.equal(root.get("result"), result));
            }
            if (dateFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("experimentDate"), dateFrom.atStartOfDay()));
            }
            if (dateTo != null) {
                predicates.add(cb.lessThan(root.get("experimentDate"), dateTo.plusDays(1).atStartOfDay()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), Math.min(Math.max(size, 1), Constants.MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.ASC, "id"));
        return PageResult.of(experimentRepository.findAll(spec, pageable), this::toVO);
    }

    @Transactional(readOnly = true)
    public ExperimentVO get(Long id) {
        return toVO(getById(id));
    }

    /**
     * 修改检测实验。编辑时判定结果始终按实测数据与允许范围重新计算，避免沿用旧的判定值。
     */
    @Transactional
    public void update(Long id, ExperimentRequest request) {
        Experiment experiment = getById(id);
        Detector detector = getDetector(request.getDetectorId());
        Inspector inspector = getInspector(request.getInspectorId());
        experiment.setDetector(detector);
        experiment.setInspector(inspector);
        applyRequest(experiment, request);
        experiment.setResult(judgeResult(null, request.getMeasured(),
                request.getDataLower(), request.getDataUpper()));
        experimentRepository.save(experiment);
        syncReportConclusion(id, experiment.getResult());
    }

    /**
     * 实验判定结果变化后同步更新关联报告的结论。
     */
    private void syncReportConclusion(Long experimentId, String result) {
        reportRepository.findByExperimentId(experimentId).ifPresent(report -> {
            String expected = Constants.conclusion(result);
            if (!expected.equals(report.getConclusion())) {
                report.setConclusion(expected);
                reportRepository.save(report);
            }
        });
    }

    /**
     * 删除检测实验及其关联报告；删除后回收自增编号，保证编号连续。
     */
    @Transactional
    public void delete(Long id) {
        getById(id);
        reportRepository.deleteByExperimentId(id);
        experimentRepository.deleteById(id);
        AutoIncrementReset.resetAfterCommit(jdbcTemplate, "experiment");
    }

    // 内部方法

    private void applyRequest(Experiment experiment, ExperimentRequest request) {
        experiment.setExperimentDate(request.getExperimentDate());
        experiment.setItem(request.getItem());
        experiment.setGear(request.getGear());
        experiment.setPercent(request.getPercent());
        experiment.setDataLower(request.getDataLower());
        experiment.setDataUpper(request.getDataUpper());
        experiment.setMeasured(request.getMeasured());
        experiment.setResult(judgeResult(request.getResult(), request.getMeasured(),
                request.getDataLower(), request.getDataUpper()));
    }

    /**
     * 判定结果：优先使用传入值；未传入时依据实测数据自动判定。
     */
    private String judgeResult(String result, BigDecimal measured, BigDecimal lower, BigDecimal upper) {
        if (StringUtils.hasText(result)) {
            return result;
        }
        if (measured == null || lower == null || upper == null) {
            return null;
        }
        boolean inRange = measured.compareTo(lower) >= 0 && measured.compareTo(upper) <= 0;
        return inRange ? Constants.RESULT_PASS : Constants.RESULT_FAIL;
    }

    private ExperimentVO toVO(Experiment experiment) {
        ExperimentVO vo = new ExperimentVO();
        vo.setId(experiment.getId());
        Detector detector = experiment.getDetector();
        vo.setDetectorId(detector.getId());
        vo.setDetectorName(detector.getProductName()
                + (StringUtils.hasText(detector.getProductModel()) ? " " + detector.getProductModel() : ""));
        vo.setManufacturer(detector.getManufacturer());
        Inspector inspector = experiment.getInspector();
        vo.setInspectorId(inspector.getId());
        vo.setInspectorName(inspector.getName());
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

    private Experiment getById(Long id) {
        return experimentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("检测实验不存在：" + id));
    }

    private Detector getDetector(Long id) {
        return detectorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("被检测设备不存在"));
    }

    private Inspector getInspector(Long id) {
        return inspectorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("检测员不存在"));
    }
}
