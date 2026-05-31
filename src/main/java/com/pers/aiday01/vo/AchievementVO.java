package com.pers.aiday01.vo;

import lombok.Data;

import java.util.List;

/**
 * 成就徽章总览视图对象
 */
@Data
public class AchievementVO {

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 当前总分
     */
    private Integer totalScore;

    /**
     * 当前等级名称，如 "达人"
     */
    private String levelName;

    /**
     * 等级图标，如 "🤩"
     */
    private String levelIcon;

    /**
     * 下一等级名称（已达最高则为null）
     */
    private String nextLevelName;

    /**
     * 下一等级所需分数
     */
    private Integer nextLevelScore;

    /**
     * 当前等级进度百分比（0-100）
     */
    private Integer levelProgress;

    /**
     * 所有徽章列表（包含已获得和未获得）
     */
    private List<BadgeVO> badges;

    /**
     * 已获得的徽章数量
     */
    private Integer achievedCount;

    /**
     * 徽章总数
     */
    private Integer totalCount;
}
