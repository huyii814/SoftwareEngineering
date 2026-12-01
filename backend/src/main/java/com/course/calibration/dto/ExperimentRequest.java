package com.course.calibration.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检测实验录入请求参数。
 */
@Data
public class ExperimentRequest {

    @NotNull(message = "请选择被检测设备")
    private Long detectorId;

    @NotNull(message = "请选择检测员")
    private Long inspectorId;

    @NotNull(message = "实验日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime experimentDate;

    @NotBlank(message = "实验项目不能为空")
    @Pattern(regexp = "PT1|PT2|CT1|CT2", message = "实验项目只能为PT1/PT2/CT1/CT2")
    private String item;

    private String gear;

    private BigDecimal percent;

    private BigDecimal dataLower;

    private BigDecimal dataUpper;

    private BigDecimal measured;

    /** 判定结果，留空时系统根据实测数据与允许范围自动判定 */
    private String result;
}
