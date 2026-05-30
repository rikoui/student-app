package com.pers.aiday01.vo;

import lombok.Data;

/**
 * 学生排名视图对象
 */
@Data
public class StudentRankVO {

    private Long id;
    private String name;
    private String avatar;
    private String className;
    private Integer totalScore;
    private Integer rank;
}
