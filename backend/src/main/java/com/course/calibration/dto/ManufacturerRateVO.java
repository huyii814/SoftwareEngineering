package com.course.calibration.dto;

import lombok.Data;

/**
 * 按厂商统计合格率。
 */
@Data
public class ManufacturerRateVO {

    private String manufacturer;

    private long total;

    private long passCount;

    private double passRate;
}
