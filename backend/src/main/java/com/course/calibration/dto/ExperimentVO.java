package com.course.calibration.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExperimentVO {

    private Long id;

    private Long detectorId;

    private String detectorName;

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
