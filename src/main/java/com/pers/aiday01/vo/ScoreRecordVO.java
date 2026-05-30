package com.pers.aiday01.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分记录视图对象
 */
@Data
public class ScoreRecordVO {

    private Long id;
    private Long studentId;
    private String studentName;
    private Integer scoreChange;
    private String reason;
    private String operator;
    private LocalDateTime createTime;
}
