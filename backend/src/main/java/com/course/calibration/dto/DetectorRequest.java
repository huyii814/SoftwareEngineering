package com.course.calibration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 检测仪表录入请求参数。
 */
@Data
public class DetectorRequest {

    @NotBlank(message = "产品名称不能为空")
    @Size(max = 100, message = "产品名称长度不能超过100")
    private String productName;

    @Size(max = 50, message = "产品型号长度不能超过50")
    private String productModel;

    @NotBlank(message = "制造商不能为空")
    @Size(max = 100, message = "制造商长度不能超过100")
    private String manufacturer;

    private LocalDate productionDate;

    private LocalDate sendDate;

    @Size(max = 100, message = "产地长度不能超过100")
    private String origin;
}
