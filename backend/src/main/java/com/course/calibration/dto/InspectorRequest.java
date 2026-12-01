package com.course.calibration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 检测员录入请求参数。
 */
@Data
public class InspectorRequest {

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50")
    private String name;

    @Size(max = 100, message = "部门长度不能超过100")
    private String department;

    @Pattern(regexp = "^$|^[0-9-]{6,20}$", message = "联系电话格式不正确")
    private String phone;
}
