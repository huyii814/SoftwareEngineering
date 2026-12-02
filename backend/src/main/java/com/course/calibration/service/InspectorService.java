package com.course.calibration.service;

import com.course.calibration.common.AutoIncrementReset;
import com.course.calibration.common.Constants;
import com.course.calibration.dto.InspectorRequest;
import com.course.calibration.dto.PageResult;
import com.course.calibration.entity.Inspector;
import com.course.calibration.exception.BusinessException;
import com.course.calibration.repository.ExperimentRepository;
import com.course.calibration.repository.InspectorRepository;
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

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InspectorService {

    private final InspectorRepository inspectorRepository;
    private final ExperimentRepository experimentRepository;
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public Long create(InspectorRequest request) {
        Inspector inspector = new Inspector();
        applyRequest(inspector, request);
        return inspectorRepository.save(inspector).getId();
    }

    /**
     * 分页查询检测员（姓名/部门模糊匹配）。
     */
    @Transactional(readOnly = true)
    public PageResult<Inspector> page(String keyword, int page, int size) {
        Specification<Inspector> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(cb.like(root.get("name"), like),
                        cb.like(root.get("department"), like)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), Math.min(Math.max(size, 1), Constants.MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.ASC, "id"));
        return PageResult.of(inspectorRepository.findAll(spec, pageable));
    }

    @Transactional
    public void update(Long id, InspectorRequest request) {
        Inspector inspector = getById(id);
        applyRequest(inspector, request);
        inspectorRepository.save(inspector);
    }

    @Transactional
    public void delete(Long id) {
        getById(id);
        if (experimentRepository.countByInspectorId(id) > 0) {
            throw new BusinessException("该检测员已参与检测实验，无法删除");
        }
        inspectorRepository.deleteById(id);
        AutoIncrementReset.resetAfterCommit(jdbcTemplate, "inspector");
    }

    /**
     * 查询全部检测员（用于下拉选择）。
     */
    public List<Inspector> listAll() {
        return inspectorRepository.findAll();
    }

    private Inspector getById(Long id) {
        return inspectorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("检测员不存在：" + id));
    }

    private void applyRequest(Inspector inspector, InspectorRequest request) {
        inspector.setName(request.getName());
        inspector.setDepartment(request.getDepartment());
        inspector.setPhone(request.getPhone());
    }
}
