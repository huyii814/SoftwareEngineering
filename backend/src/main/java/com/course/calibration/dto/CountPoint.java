package com.course.calibration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统计图数据点。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountPoint {

    /** 标签（日期或月份） */
    private String label;

    /** 数量 */
    private long value;
}
