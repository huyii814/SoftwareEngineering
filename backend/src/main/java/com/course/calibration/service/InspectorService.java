package com.course.calibration.service;

import com.course.calibration.dto.InspectorRequest;
import com.course.calibration.entity.Inspector;
import com.course.calibration.repository.InspectorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 检测员业务服务。
 */
@Service
@RequiredArgsConstructor
public class InspectorService {

    private final InspectorRepository inspectorRepository;

    /**
     * 新增检测员。
     *
     * @param request 录入参数
     * @return 新增记录的主键
     */
    @Transactional
    public Long create(InspectorRequest request) {
        Inspector inspector = new Inspector();
        inspector.setName(request.getName());
        inspector.setDepartment(request.getDepartment());
        inspector.setPhone(request.getPhone());
        return inspectorRepository.save(inspector).getId();
    }

    /**
     * 查询全部检测员（用于下拉选择）。
     */
    public List<Inspector> listAll() {
        return inspectorRepository.findAll();
    }
}
