package com.pers.aiday01.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 加减分原因实体类
 */
@Data
@TableName("score_reason")
public class ScoreReason {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String reasonText;

    private Integer reasonType;

    private Integer scoreValue;

    private Integer sortOrder;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
