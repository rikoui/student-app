package com.pers.aiday01.dto;

import lombok.Data;

/**
 * 加减分原因请求 DTO
 */
@Data
public class ScoreReasonReqDTO {

    private String reasonText;
    private Integer reasonType;
    private Integer scoreValue;
    private Integer sortOrder;
}
