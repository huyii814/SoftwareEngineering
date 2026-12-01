package com.course.calibration.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检测实验列表视图对象（展平关联对象，供前端表格展示）。
 */
@Data
public class ExperimentVO {

    private Long id;

    private Long detectorId;

    /** 设备名称（产品名称 + 型号） */
    private String detectorName;

    /** 制造商 */
    private String manufacturer;

    private Long inspectorId;

    private String inspectorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime experimentDate;

    private String item;

    private String gear;

    private BigDecimal percent;

    private BigDecimal dataLower;

    private BigDecimal dataUpper;

    private BigDecimal measured;

    private String result;
}
