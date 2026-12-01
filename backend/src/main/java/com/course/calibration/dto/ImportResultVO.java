package com.course.calibration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportResultVO {

    /** 总行数（不含表头） */
    private int total;

    private int success;

    private int failed;

    private List<String> errors = new ArrayList<>();
}
