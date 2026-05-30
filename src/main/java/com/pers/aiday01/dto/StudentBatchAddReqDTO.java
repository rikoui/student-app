package com.pers.aiday01.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量添加学生请求 DTO
 */
@Data
public class StudentBatchAddReqDTO {

    private List<String> names;
    private String className;
}
