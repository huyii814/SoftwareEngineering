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

    private String label;

    private long value;
}
