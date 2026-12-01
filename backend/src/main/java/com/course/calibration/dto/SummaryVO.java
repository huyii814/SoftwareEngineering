package com.course.calibration.dto;

import lombok.Data;

/**
 * 首页/统计概览数据。
 */
@Data
public class SummaryVO {

    /** 检测设备总数 */
    private long detectorCount;

    /** 检测员总数 */
    private long inspectorCount;

    /** 检测实验总数 */
    private long experimentCount;

    /** 合格实验数 */
    private long passCount;

    /** 总体合格率（百分比，保留两位小数） */
    private double passRate;

    /** 本月检测数量 */
    private long currentMonthCount;

    /** 近30天检测数量 */
    private long last30DaysCount;
}
