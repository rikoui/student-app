package com.pers.aiday01.vo;

import lombok.Data;

/**
 * 成就徽章视图对象
 */
@Data
public class BadgeVO {

    /**
     * 徽章唯一标识，如 "streak_3", "maxscore_10"
     */
    private String badgeKey;

    /**
     * 徽章名称，如 "初露锋芒", "大奖励"
     */
    private String badgeName;

    /**
     * 徽章图标（Emoji），如 "🔥", "🎖️"
     */
    private String badgeIcon;

    /**
     * 徽章描述，如 "连续3天获得加分"
     */
    private String badgeDesc;

    /**
     * 是否已获得
     */
    private boolean achieved;

    /**
     * 当前值（如当前连续天数=5）
     */
    private Integer currentValue;

    /**
     * 目标值（如目标连续天数=7）
     */
    private Integer targetValue;

    /**
     * 创建徽章通用工厂方法
     */
    public static BadgeVO of(String key, String name, String icon, String desc, boolean achieved, Integer current, Integer target) {
        BadgeVO badge = new BadgeVO();
        badge.badgeKey = key;
        badge.badgeName = name;
        badge.badgeIcon = icon;
        badge.badgeDesc = desc;
        badge.achieved = achieved;
        badge.currentValue = current;
        badge.targetValue = target;
        return badge;
    }

    /**
     * 创建已获得的徽章
     */
    public static BadgeVO achieved(String key, String name, String icon, String desc, Integer current, Integer target) {
        BadgeVO badge = new BadgeVO();
        badge.badgeKey = key;
        badge.badgeName = name;
        badge.badgeIcon = icon;
        badge.badgeDesc = desc;
        badge.achieved = true;
        badge.currentValue = current;
        badge.targetValue = target;
        return badge;
    }

    /**
     * 创建未获得的徽章
     */
    public static BadgeVO notAchieved(String key, String name, String icon, String desc, Integer current, Integer target) {
        BadgeVO badge = new BadgeVO();
        badge.badgeKey = key;
        badge.badgeName = name;
        badge.badgeIcon = icon;
        badge.badgeDesc = desc;
        badge.achieved = false;
        badge.currentValue = current;
        badge.targetValue = target;
        return badge;
    }
}
