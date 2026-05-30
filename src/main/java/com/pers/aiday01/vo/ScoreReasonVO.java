package com.pers.aiday01.vo;

import lombok.Data;

/**
 * 加减分原因视图对象
 */
@Data
public class ScoreReasonVO {

    private Long id;
    private String reasonText;
    private Integer reasonType;
    private Integer scoreValue;
    private Integer sortOrder;
}
