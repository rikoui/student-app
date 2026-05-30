package com.pers.aiday01.dto;

import lombok.Data;

/**
 * 加减分请求 DTO
 */
@Data
public class ScoreChangeReqDTO {

    private Long studentId;
    private Integer scoreChange;
    private String reason;
    private String operator;
}
