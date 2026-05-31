package com.pers.aiday01.service;

import com.pers.aiday01.vo.AchievementVO;

/**
 * 成就徽章服务接口
 */
public interface AchievementService {

    /**
     * 计算指定学生的成就徽章信息（动态计算，不存库）
     *
     * @param studentId 学生ID
     * @return 成就信息VO
     */
    AchievementVO calculateAchievement(Long studentId);
}
