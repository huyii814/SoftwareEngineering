package com.course.calibration.dto;

import lombok.Data;

/**
 * 按厂商统计合格率。
 */
@Data
public class ManufacturerRateVO {

    /** 厂商 */
    private String manufacturer;

    /** 检测总数 */
    private long total;

    /** 合格数 */
    private long passCount;

    /** 合格率（百分比，保留两位小数） */
    private double passRate;
}
