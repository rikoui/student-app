package com.pers.aiday01.utils;

import com.pers.aiday01.common.exception.BusinessException;
import com.pers.aiday01.common.result.ResultCode;
import com.pers.aiday01.dto.RowErrorDTO;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel 学生数据导入解析工具
 * <p>
 * Excel 模板格式（第一行为表头）：
 * 列A: 姓名（必填）
 * 列B: 班级（必填）
 * 示例：
 * | 姓名   | 班级     |
 * | 张三   | 一年一班 |
 * | 李四   | 一年一班 |
 */
@Slf4j
@Component
public class ExcelParser {

    private static final String XLSX_EXTENSION = "xlsx";
    private static final String XLS_EXTENSION = "xls";
    private static final String COLUMN_NAME = "姓名";
    private static final String COLUMN_CLASS = "班级";

    /**
     * 解析上传的 Excel 文件，提取学生数据
     *
     * @param file 上传的 Excel 文件
     * @return 解析结果，包含成功列表和错误列表
     */
    public ImportResultDTO parseExcel(MultipartFile file) {
        long startTime = System.currentTimeMillis();
        ImportResultDTO result = new ImportResultDTO();
        List<RowErrorDTO> errors = new ArrayList<>();

        // 初始化 response 容器，避免 null
        result.setResponse(new JSONObject());

        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null) {
            result.setAttachmentFileName(originalFilename);
            result.setAttachmentFileSize(String.valueOf(file.getSize()));
        }

        // 1. 校验文件格式
        if (!isSupportedFormat(originalFilename)) {
            throw new BusinessException(ResultCode.INVALID_EXCEL_FORMAT);
        }

        // 2. 读取 Excel
        try (Workbook workbook = createWorkbook(file, originalFilename)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new BusinessException(ResultCode.EXCEL_IMPORT_FAILED, "Excel文件中没有工作表");
            }

            // 3. 校验表头
            validateHeader(sheet);

            // 4. 逐行解析数据
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) {
                    continue; // 跳过空行
                }

                int rowIndex = i + 1; // 行号从1开始
                String name = getCellStringValue(row, 0);
                String className = getCellStringValue(row, 1);

                // 校验姓名
                if (!StringUtils.hasText(name)) {
                    errors.add(new RowErrorDTO(rowIndex, "姓名为必填项", getRowText(row)));
                    result.setFailureCount(result.getFailureCount() == null ? 1 : result.getFailureCount() + 1);
                    continue;
                }

                // 校验班级
                if (!StringUtils.hasText(className)) {
                    errors.add(new RowErrorDTO(rowIndex, "班级为必填项", getRowText(row)));
                    result.setFailureCount(result.getFailureCount() == null ? 1 : result.getFailureCount() + 1);
                    continue;
                }

                // 数据合法，存入 name:className 格式，由 Service 层保存
                String rowData = String.format("%s|%s", name.trim(), className.trim());
                // 通过 result.response 传递成功数据
                result.getResponse().put(String.valueOf(rowIndex), rowData);
                result.setSuccessCount(result.getSuccessCount() == null ? 1 : result.getSuccessCount() + 1);
            }

        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            log.error("Excel 文件读取失败", e);
            throw new BusinessException(ResultCode.EXCEL_IMPORT_FAILED, "Excel 文件读取失败: " + e.getMessage());
        }

        // 5. 计算耗时并设置状态
        long duration = System.currentTimeMillis() - startTime;
        result.setDuration(duration + "ms");
        result.setStatus(errors.isEmpty() ? "success" : "errors");
        result.setFailureCount(result.getFailureCount() == null ? 0 : result.getFailureCount());
        result.setSuccessCount(result.getSuccessCount() == null ? 0 : result.getSuccessCount());

        return result;
    }

    /**
     * 校验文件是否为支持的格式
     */
    private boolean isSupportedFormat(String filename) {
        if (filename == null) {
            return false;
        }
        String lower = filename.toLowerCase();
        return lower.endsWith(XLSX_EXTENSION) || lower.endsWith(XLS_EXTENSION);
    }

    /**
     * 创建工作簿实例
     */
    private Workbook createWorkbook(MultipartFile file, String filename) throws IOException {
        if (filename != null && filename.toLowerCase().endsWith(XLSX_EXTENSION)) {
            return new XSSFWorkbook(file.getInputStream());
        } else {
            return new HSSFWorkbook(file.getInputStream());
        }
    }

    /**
     * 校验表头行
     */
    private void validateHeader(Sheet sheet) {
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            throw new BusinessException(ResultCode.INVALID_EXCEL_FORMAT, "Excel格式错误：缺少表头行");
        }

        String col0 = getCellStringValue(headerRow, 0);
        String col1 = getCellStringValue(headerRow, 1);

        if (!COLUMN_NAME.equals(col0) || !COLUMN_CLASS.equals(col1)) {
            throw new BusinessException(ResultCode.INVALID_EXCEL_FORMAT,
                    "Excel表头格式错误，期望: [姓名, 班级]，实际: [" + col0 + ", " + col1 + "]");
        }
    }

    /**
     * 判断行是否全为空
     */
    private boolean isRowEmpty(Row row) {
        for (int c = 0; c < 2; c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    /**
     * 获取单元格字符串值
     */
    private String getCellStringValue(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return null;
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            case BLANK -> "";
            default -> null;
        };
    }

    /**
     * 将行数据转换为展示文本
     */
    private String getRowText(Row row) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < row.getLastCellNum(); c++) {
            if (c > 0) sb.append(" | ");
            Cell cell = row.getCell(c);
            sb.append(cell != null ? cell.toString() : "(空)");
        }
        return sb.toString();
    }
}
