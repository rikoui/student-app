package com.pers.aiday01.dto;

import lombok.Data;

/**
 * Excel 行错误信息
 * 用于记录导入过程中每一行的校验错误
 */
@Data
public class RowErrorDTO {

    /** 行号（从1开始） */
    private Integer rowIndex;

    /** 错误原因 */
    private String errorMessage;

    /** 该行原始数据（用于排查问题） */
    private String rowData;

    public RowErrorDTO(Integer rowIndex, String errorMessage, String rowData) {
        this.rowIndex = rowIndex;
        this.errorMessage = errorMessage;
        this.rowData = rowData;
    }
}
