package com.course.calibration.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReportVO {

    private Long reportId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reportDate;

    private String conclusion;

    // ---- 被检设备信息 ----
    private Long detectorId;
    private String productName;
    private String productModel;
    private String manufacturer;
    private LocalDate productionDate;
    private LocalDate sendDate;
    private String origin;

    // ---- 检测实验信息 ----
    private Long experimentId;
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
