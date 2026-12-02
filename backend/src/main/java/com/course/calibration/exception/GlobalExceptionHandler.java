package com.course.calibration.exception;

import com.course.calibration.common.Result;
import com.fasterxml.jackson.databind.JsonMappingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

/**
 * 全局异常处理器，统一将异常转换为 {@link Result} 响应。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 请求字段名 -> 中文名称，用于拼装解析失败的提示 */
    private static final Map<String, String> FIELD_LABELS = Map.ofEntries(
            Map.entry("measured", "实测数据"),
            Map.entry("dataLower", "数据下限"),
            Map.entry("dataUpper", "数据上限"),
            Map.entry("percent", "百分比"),
            Map.entry("experimentDate", "实验日期"),
            Map.entry("productionDate", "生产日期"),
            Map.entry("sendDate", "送检日期"),
            Map.entry("detectorId", "被检测设备"),
            Map.entry("item", "实验项目"));

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidation(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String msg = fieldError == null ? "参数校验失败" : fieldError.getDefaultMessage();
        return Result.error(400, msg);
    }

    /**
     * 请求体字段类型不匹配（如数值填了文字、日期格式错误）时给出具体字段的提示。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        String field = null;
        Throwable cause = e.getCause();
        if (cause instanceof JsonMappingException mappingException && !mappingException.getPath().isEmpty()) {
            field = mappingException.getPath().get(0).getFieldName();
        }
        String label = FIELD_LABELS.getOrDefault(field, field);
        log.warn("请求参数解析失败：{}", e.getMessage());
        return Result.error(400, label == null ? "请求参数格式不正确" : "参数格式不正确：" + label);
    }

    /**
     * 静态资源或接口路径不存在时返回 404，不打印异常堆栈。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleNotFound(NoResourceFoundException e) {
        log.warn("请求资源不存在：{}", e.getResourcePath());
        return Result.error(404, "请求的资源不存在");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleOther(Exception e) {
        log.error("系统异常", e);
        return Result.error(500, "系统内部错误");
    }
}
