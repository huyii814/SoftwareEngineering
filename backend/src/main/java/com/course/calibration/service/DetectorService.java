package com.course.calibration.service;

import com.course.calibration.dto.DetectorRequest;
import com.course.calibration.dto.PageResult;
import com.course.calibration.entity.Detector;
import com.course.calibration.exception.BusinessException;
import com.course.calibration.repository.DetectorRepository;
import com.course.calibration.repository.ExperimentRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 检测仪表业务服务。
 */
@Service
@RequiredArgsConstructor
public class DetectorService {

    private final DetectorRepository detectorRepository;
    private final ExperimentRepository experimentRepository;

    /**
     * 新增检测仪表。
     *
     * @param request 录入参数
     * @return 新增记录的主键
     */
    @Transactional
    public Long create(DetectorRequest request) {
        Detector detector = new Detector();
        applyRequest(detector, request);
        return detectorRepository.save(detector).getId();
    }

    /**
     * 分页查询检测仪表。
     *
     * @param keyword      产品名称/型号关键字（模糊匹配）
     * @param manufacturer 制造商关键字（模糊匹配）
     * @param page         页码（从 1 开始）
     * @param size         每页大小
     */
    @Transactional(readOnly = true)
    public PageResult<Detector> page(String keyword, String manufacturer, int page, int size) {
        Specification<Detector> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(cb.like(root.get("productName"), like),
                        cb.like(root.get("productModel"), like)));
            }
            if (StringUtils.hasText(manufacturer)) {
                predicates.add(cb.like(root.get("manufacturer"), "%" + manufacturer.trim() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size,
                Sort.by(Sort.Direction.DESC, "id"));
        return PageResult.of(detectorRepository.findAll(spec, pageable));
    }

    /**
     * 修改检测仪表。
     */
    @Transactional
    public void update(Long id, DetectorRequest request) {
        Detector detector = getById(id);
        applyRequest(detector, request);
        detectorRepository.save(detector);
    }

    /**
     * 删除检测仪表。存在检测实验的设备不允许删除，保证数据完整性。
     */
    @Transactional
    public void delete(Long id) {
        getById(id);
        if (experimentRepository.countByDetectorId(id) > 0) {
            throw new BusinessException("该设备下已存在检测实验记录，无法删除");
        }
        detectorRepository.deleteById(id);
    }

    /**
     * 查询全部检测仪表（用于下拉选择）。
     */
    public List<Detector> listAll() {
        return detectorRepository.findAll();
    }

    private Detector getById(Long id) {
        return detectorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("检测仪表不存在：" + id));
    }

    private void applyRequest(Detector detector, DetectorRequest request) {
        detector.setProductName(request.getProductName());
        detector.setProductModel(request.getProductModel());
        detector.setManufacturer(request.getManufacturer());
        detector.setProductionDate(request.getProductionDate());
        detector.setSendDate(request.getSendDate());
        detector.setOrigin(request.getOrigin());
    }
}
