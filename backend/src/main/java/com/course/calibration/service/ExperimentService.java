package com.course.calibration.service;

import com.course.calibration.common.Constants;
import com.course.calibration.dto.ExperimentRequest;
import com.course.calibration.entity.Detector;
import com.course.calibration.entity.Experiment;
import com.course.calibration.entity.Inspector;
import com.course.calibration.exception.BusinessException;
import com.course.calibration.repository.DetectorRepository;
import com.course.calibration.repository.ExperimentRepository;
import com.course.calibration.repository.InspectorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

/**
 * 检测实验业务服务。
 */
@Service
@RequiredArgsConstructor
public class ExperimentService {

    private final ExperimentRepository experimentRepository;
    private final DetectorRepository detectorRepository;
    private final InspectorRepository inspectorRepository;

    /**
     * 新增检测实验。判定结果留空时，根据实测数据是否落在[数据下限,数据上限]内自动判定。
     *
     * @param request 录入参数
     * @return 新增记录的主键
     */
    @Transactional
    public Long create(ExperimentRequest request) {
        Detector detector = detectorRepository.findById(request.getDetectorId())
                .orElseThrow(() -> new BusinessException("被检测设备不存在"));
        Inspector inspector = inspectorRepository.findById(request.getInspectorId())
                .orElseThrow(() -> new BusinessException("检测员不存在"));

        Experiment experiment = new Experiment();
        experiment.setDetector(detector);
        experiment.setInspector(inspector);
        experiment.setExperimentDate(request.getExperimentDate());
        experiment.setItem(request.getItem());
        experiment.setGear(request.getGear());
        experiment.setPercent(request.getPercent());
        experiment.setDataLower(request.getDataLower());
        experiment.setDataUpper(request.getDataUpper());
        experiment.setMeasured(request.getMeasured());
        experiment.setResult(judgeResult(request.getResult(), request.getMeasured(),
                request.getDataLower(), request.getDataUpper()));
        return experimentRepository.save(experiment).getId();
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
}
