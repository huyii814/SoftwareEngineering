package com.course.calibration.service;

import com.course.calibration.common.Constants;
import com.course.calibration.dto.DetectorRequest;
import com.course.calibration.dto.ExperimentRequest;
import com.course.calibration.dto.ImportResultVO;
import com.course.calibration.dto.InspectorRequest;
import com.course.calibration.exception.BusinessException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

/**
 * 批量导入服务：解析 CSV / Excel 文件，逐行校验并入库。
 * <p>CSV 第一行、Excel 第一行均视为表头。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_SECOND_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<DateTimeFormatter> DATETIME_FORMATS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    private static final String SUFFIX_CSV = ".csv";
    private static final String SUFFIX_XLSX = ".xlsx";

    private static final Map<String, List<String>> EXPECTED_HEADERS = Map.of(
            "detector", List.of("产品名称", "产品型号", "制造商", "生产日期", "送检日期", "产地"),
            "inspector", List.of("姓名", "所属部门", "联系电话"),
            "experiment", List.of("设备编号", "检测员编号", "实验日期", "实验项目", "档位",
                    "百分比", "数据下限", "数据上限", "实测数据", "判定结果"));

    private final DetectorService detectorService;
    private final InspectorService inspectorService;
    private final ExperimentService experimentService;
    private final Validator validator;

    /**
     * 按类型导入数据。
     * @param type detector / inspector / experiment
     * @param file 上传的 CSV 或 Excel 文件
     */
    public ImportResultVO importData(String type, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的文件");
        }
        List<List<String>> all = readRows(file);
        if (all.isEmpty()) {
            throw new BusinessException("文件中没有数据");
        }
        List<String> expected = EXPECTED_HEADERS.get(type);
        if (expected == null) {
            throw new BusinessException("不支持的导入类型：" + type);
        }
        checkHeader(type, all.get(0), expected);
        List<List<String>> rows = all.subList(1, all.size());
        return switch (type) {
            case "detector" -> importDetectors(rows);
            case "inspector" -> importInspectors(rows);
            case "experiment" -> importExperiments(rows);
            default -> throw new BusinessException("不支持的导入类型：" + type);
        };
    }

    /**
     * 生成导入模板 CSV 内容。
     */
    public String template(String type) {
        return switch (type) {
            case "detector" -> "产品名称,产品型号,制造商,生产日期,送检日期,产地\n"
                    + "二次压降检测仪,YD-300,华仪电气,2025-05-01,2026-11-20,上海\n";
            case "inspector" -> "姓名,所属部门,联系电话\n"
                    + "王强,计量检测中心,13800000003\n";
            case "experiment" -> "设备编号,检测员编号,实验日期,实验项目,档位,百分比,数据下限,数据上限,实测数据,判定结果\n"
                    + "1,1,2026-11-25 09:00,PT1,100V,20,19.6,20.4,20.0,\n";
            default -> throw new BusinessException("不支持的导入类型：" + type);
        };
    }

    // 各类型导入

    private ImportResultVO importDetectors(List<List<String>> rows) {
        return importRows(rows, cols -> {
            DetectorRequest request = new DetectorRequest();
            request.setProductName(cell(cols, 0));
            request.setProductModel(cell(cols, 1));
            request.setManufacturer(cell(cols, 2));
            request.setProductionDate(parseDate(cell(cols, 3)));
            request.setSendDate(parseDate(cell(cols, 4)));
            request.setOrigin(cell(cols, 5));
            return request;
        }, request -> detectorService.create((DetectorRequest) request));
    }

    private ImportResultVO importInspectors(List<List<String>> rows) {
        return importRows(rows, cols -> {
            InspectorRequest request = new InspectorRequest();
            request.setName(cell(cols, 0));
            request.setDepartment(cell(cols, 1));
            request.setPhone(cell(cols, 2));
            return request;
        }, request -> inspectorService.create((InspectorRequest) request));
    }

    private ImportResultVO importExperiments(List<List<String>> rows) {
        return importRows(rows, cols -> {
            ExperimentRequest request = new ExperimentRequest();
            request.setDetectorId(parseLong(cell(cols, 0), "设备编号"));
            request.setInspectorId(parseLong(cell(cols, 1), "检测员编号"));
            request.setExperimentDate(parseDateTime(cell(cols, 2)));
            request.setItem(cell(cols, 3));
            request.setGear(cell(cols, 4));
            request.setPercent(parseDecimal(cell(cols, 5)));
            request.setDataLower(parseDecimal(cell(cols, 6)));
            request.setDataUpper(parseDecimal(cell(cols, 7)));
            request.setMeasured(parseDecimal(cell(cols, 8)));
            request.setResult(cell(cols, 9));
            return request;
        }, request -> experimentService.create((ExperimentRequest) request));
    }

    /**
     * 通用逐行导入：构造 -> 校验 -> 保存，失败记录行号与原因。
     */
    private <T> ImportResultVO importRows(List<List<String>> rows, Function<List<String>, T> builder,
                                          Function<T, Long> saver) {
        ImportResultVO result = new ImportResultVO();
        result.setTotal(rows.size());
        int success = 0;
        for (int i = 0; i < rows.size(); i++) {
            List<String> cols = rows.get(i);
            int rowNo = i + 2; // 表头占第1行，数据从第2行开始
            try {
                T request = builder.apply(cols);
                String violation = firstViolation(request);
                if (violation != null) {
                    throw new BusinessException(violation);
                }
                saver.apply(request);
                success++;
            } catch (BusinessException e) {
                result.getErrors().add("第" + rowNo + "行：" + e.getMessage());
            } catch (Exception e) {
                log.warn("导入第{}行失败", rowNo, e);
                result.getErrors().add("第" + rowNo + "行：数据格式错误");
            }
        }
        result.setSuccess(success);
        result.setFailed(result.getTotal() - success);
        return result;
    }

    private String firstViolation(Object request) {
        Set<ConstraintViolation<Object>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            return null;
        }
        return violations.iterator().next().getMessage();
    }

    // 文件解析

    /**
     * 校验表头与导入类型是否匹配，避免把某一类型的文件上传到另一类型的导入位置。
     */
    private void checkHeader(String type, List<String> header, List<String> expected) {
        List<String> actual = header.stream().map(String::trim).toList();
        boolean matched = actual.size() >= expected.size()
                && actual.subList(0, expected.size()).equals(expected);
        if (!matched) {
            throw new BusinessException("文件表头与" + typeName(type) + "导入不符，应为："
                    + String.join(",", expected));
        }
    }

    private String typeName(String type) {
        return switch (type) {
            case "detector" -> "检测仪表";
            case "inspector" -> "检测员";
            case "experiment" -> "检测实验";
            default -> type;
        };
    }

    private List<List<String>> readRows(MultipartFile file) {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        try {
            if (name.endsWith(SUFFIX_CSV)) {
                return readCsv(file.getBytes());
            }
            if (name.endsWith(SUFFIX_XLSX)) {
                return readExcel(file.getBytes());
            }
            throw new BusinessException("仅支持 .csv 与 .xlsx 格式的文件");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("解析导入文件失败", e);
            throw new BusinessException("文件解析失败，请检查文件格式");
        }
    }

    private List<List<String>> readCsv(byte[] bytes) throws Exception {
        String content = decodeText(bytes);
        List<List<String>> rows = new ArrayList<>();
        try (Reader reader = new InputStreamReader(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
             CSVReader csvReader = new CSVReaderBuilder(reader).build()) {
            String[] line;
            while ((line = csvReader.readNext()) != null) {
                if (isBlankLine(line)) {
                    continue;
                }
                List<String> cols = new ArrayList<>();
                for (String value : line) {
                    cols.add(value == null ? "" : value.trim());
                }
                rows.add(cols);
            }
        }
        return rows;
    }

    private List<List<String>> readExcel(byte[] bytes) throws Exception {
        List<List<String>> rows = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                List<String> cols = new ArrayList<>();
                int lastCell = Math.max(row.getLastCellNum(), 0);
                for (int j = 0; j < lastCell; j++) {
                    cols.add(cellToString(row.getCell(j), formatter));
                }
                if (isBlankLine(cols.toArray(new String[0]))) {
                    continue;
                }
                rows.add(cols);
            }
        }
        return rows;
    }

    private String cellToString(Cell cell, DataFormatter formatter) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            LocalDateTime value = cell.getLocalDateTimeCellValue();
            return value.toLocalTime().equals(LocalTime.MIDNIGHT)
                    ? value.format(DATE_FORMAT)
                    : value.format(DATETIME_SECOND_FORMAT);
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
        }
        return formatter.formatCellValue(cell).trim();
    }

    /**
     * 解码文本：去除 UTF-8 BOM；无法按 UTF-8 严格解码时回退 GBK（兼容 Excel 导出的中文 CSV）。
     */
    private String decodeText(byte[] bytes) {
        int offset = (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) ? 3 : 0;
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes, offset, bytes.length - offset))
                    .toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, offset, bytes.length - offset, Charset.forName("GBK"));
        }
    }

    private boolean isBlankLine(String[] line) {
        for (String value : line) {
            if (StringUtils.hasText(value)) {
                return false;
            }
        }
        return true;
    }

    // 单元格与类型转换

    private String cell(List<String> cols, int index) {
        if (index >= cols.size()) {
            return null;
        }
        String value = cols.get(index);
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private Long parseLong(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(fieldName + "不能为空");
        }
        try {
            return Long.valueOf(value.trim().replace(".0", ""));
        } catch (NumberFormatException e) {
            throw new BusinessException(fieldName + "格式不正确");
        }
    }

    private BigDecimal parseDecimal(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("数值格式不正确：" + value);
        }
    }

    private LocalDate parseDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return LocalDate.parse(normalizeDate(value));
        } catch (Exception e) {
            throw new BusinessException("日期格式不正确（应为 yyyy-MM-dd 或 yyyy/M/d）：" + value);
        }
    }

    private LocalDateTime parseDateTime(String value) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException("实验日期不能为空");
        }
        String text = normalizeDate(value);
        for (DateTimeFormatter formatter : DATETIME_FORMATS) {
            try {
                return LocalDateTime.parse(text, formatter);
            } catch (Exception ignored) {
                // 尝试下一种格式
            }
        }
        try {
            return LocalDate.parse(text).atStartOfDay();
        } catch (Exception ignored) {
            // 不是纯日期
        }
        throw new BusinessException("实验日期格式不正确（应为 yyyy-MM-dd HH:mm 或 yyyy/M/d H:mm）：" + value);
    }

    /**
     * 兼容 Excel 保存的日期格式：把 yyyy/M/d、yyyy-M-d 统一为 yyyy-MM-dd，个位月日补零。
     */
    private String normalizeDate(String value) {
        String text = value.trim().replace('/', '-').replace('　', ' ').trim();
        String[] parts = text.split(" ");
        String[] dateParts = parts[0].split("-");
        if (dateParts.length != 3) {
            return text;
        }
        StringBuilder builder = new StringBuilder();
        builder.append(dateParts[0]).append('-');
        builder.append(String.format("%02d", Integer.parseInt(dateParts[1]))).append('-');
        builder.append(String.format("%02d", Integer.parseInt(dateParts[2])));
        if (parts.length > 1) {
            String time = parts[1];
            String[] timeParts = time.split(":");
            if (timeParts.length >= 2) {
                builder.append(' ').append(String.format("%02d", Integer.parseInt(timeParts[0])))
                        .append(':').append(String.format("%02d", Integer.parseInt(timeParts[1])));
                if (timeParts.length >= 3) {
                    builder.append(':').append(String.format("%02d", Integer.parseInt(timeParts[2])));
                }
            }
        }
        return builder.toString();
    }
}
