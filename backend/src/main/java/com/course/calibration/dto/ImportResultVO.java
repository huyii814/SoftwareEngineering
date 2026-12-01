package com.course.calibration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 批量导入结果。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportResultVO {

    /** 总行数（不含表头） */
    private int total;

    /** 成功导入行数 */
    private int success;

    /** 失败行数 */
    private int failed;

    /** 错误明细，格式：第N行：原因 */
    private List<String> errors = new ArrayList<>();
}
