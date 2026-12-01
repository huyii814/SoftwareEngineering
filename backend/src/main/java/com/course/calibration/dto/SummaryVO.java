package com.course.calibration.dto;

import lombok.Data;

/**
 * 首页/统计概览数据。
 */
@Data
public class SummaryVO {

    private long detectorCount;

    private long inspectorCount;

    private long experimentCount;

    private long passCount;

    private double passRate;

    private long currentMonthCount;

    private long last30DaysCount;
}
