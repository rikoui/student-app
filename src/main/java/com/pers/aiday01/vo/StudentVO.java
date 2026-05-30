package com.pers.aiday01.vo;

import lombok.Data;

/**
 * 学生视图对象
 */
@Data
public class StudentVO {

    private Long id;
    private String name;
    private String avatar;
    private String className;
    private Integer totalScore;
}
