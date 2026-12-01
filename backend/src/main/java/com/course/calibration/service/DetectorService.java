package com.course.calibration.service;

import com.course.calibration.dto.DetectorRequest;
import com.course.calibration.entity.Detector;
import com.course.calibration.repository.DetectorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 检测仪表业务服务。
 */
@Service
@RequiredArgsConstructor
public class DetectorService {

    private final DetectorRepository detectorRepository;

    /**
     * 新增检测仪表。
     *
     * @param request 录入参数
     * @return 新增记录的主键
     */
    @Transactional
    public Long create(DetectorRequest request) {
        Detector detector = new Detector();
        detector.setProductName(request.getProductName());
        detector.setProductModel(request.getProductModel());
        detector.setManufacturer(request.getManufacturer());
        detector.setProductionDate(request.getProductionDate());
        detector.setSendDate(request.getSendDate());
        detector.setOrigin(request.getOrigin());
        return detectorRepository.save(detector).getId();
    }

    /**
     * 查询全部检测仪表（用于下拉选择）。
     */
    public List<Detector> listAll() {
        return detectorRepository.findAll();
    }
}
