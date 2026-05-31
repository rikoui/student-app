package com.pers.aiday01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pers.aiday01.common.exception.BusinessException;
import com.pers.aiday01.common.result.ResultCode;
import com.pers.aiday01.entity.ScoreRecord;
import com.pers.aiday01.entity.Student;
import com.pers.aiday01.mapper.ScoreRecordMapper;
import com.pers.aiday01.mapper.StudentMapper;
import com.pers.aiday01.service.AchievementService;
import com.pers.aiday01.vo.AchievementVO;
import com.pers.aiday01.vo.BadgeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 成就徽章服务实现类
 * 所有成就动态计算，不存入数据库
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {

    private final StudentMapper studentMapper;
    private final ScoreRecordMapper scoreRecordMapper;

    /**
     * 等级名称常量
     */
    private static final String LEVEL_NOOB = "学渣";
    private static final String LEVEL_NORMAL = "普通";
    private static final String LEVEL_EXCELLENT = "优秀";
    private static final String LEVEL_EXPERT = "达人";
    private static final String LEVEL_STAR = "之星";
    private static final String LEVEL_KING = "王者";

    /**
     * 等级图标常量
     */
    private static final String ICON_NOOB = "😅";
    private static final String ICON_NORMAL = "😊";
    private static final String ICON_EXCELLENT = "😎";
    private static final String ICON_EXPERT = "🤩";
    private static final String ICON_STAR = "⭐";
    private static final String ICON_KING = "👑";

    @Override
    public AchievementVO calculateAchievement(Long studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException(ResultCode.STUDENT_NOT_FOUND);
        }

        // 查询该学生全部积分记录（按时间升序）
        LambdaQueryWrapper<ScoreRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreRecord::getStudentId, studentId)
                .orderByAsc(ScoreRecord::getCreateTime);
        List<ScoreRecord> allRecords = scoreRecordMapper.selectList(wrapper);

        Integer totalScore = student.getTotalScore() != null ? student.getTotalScore() : 0;

        // 计算等级信息
        LevelInfo levelInfo = computeLevel(totalScore);

        // 组装所有徽章
        List<BadgeVO> badges = new ArrayList<>();

        // 维度1：连续加分天数徽章
        int consecutiveDays = computeConsecutivePositiveDays(allRecords);
        badges.add(BadgeVO.of("streak_3", "初露锋芒", "🔥", "连续3天获得加分", consecutiveDays >= 3, consecutiveDays, 3));
        badges.add(BadgeVO.of("streak_7", "持之以恒", "🔥", "连续7天获得加分", consecutiveDays >= 7, consecutiveDays, 7));
        badges.add(BadgeVO.of("streak_14", "坚持不懈", "💪", "连续14天获得加分", consecutiveDays >= 14, consecutiveDays, 14));
        badges.add(BadgeVO.of("streak_30", "月度达人", "🏆", "连续30天获得加分", consecutiveDays >= 30, consecutiveDays, 30));

        // 维度2：单次最高加分徽章
        int maxScore = computeMaxSingleScore(allRecords);
        badges.add(BadgeVO.of("maxscore_5", "小奖励", "🎖️", "单次加分达到5分", maxScore >= 5, maxScore, 5));
        badges.add(BadgeVO.of("maxscore_10", "大奖励", "🎖️", "单次加分达到10分", maxScore >= 10, maxScore, 10));
        badges.add(BadgeVO.of("maxscore_20", "超级奖励", "🏅", "单次加分达到20分", maxScore >= 20, maxScore, 20));

        // 维度3：进步之星徽章
        boolean isProgressStar = computeProgressStar(allRecords, student);
        int recent7DaysGain = computeRecent7DaysGain(allRecords);
        double avgDaily = computeAvgDailyGain(student);
        int progressTarget = (int) Math.ceil(avgDaily * 7);
        badges.add(BadgeVO.of("progress_star", "进步之星", "📈", "最近7天增长超过历史平均", isProgressStar, recent7DaysGain, Math.max(progressTarget, 1)));

        // 维度4：累计记录数徽章
        int recordCount = allRecords.size();
        badges.add(BadgeVO.of("record_10", "初出茅庐", "📝", "积分记录达到10条", recordCount >= 10, recordCount, 10));
        badges.add(BadgeVO.of("record_50", "勤学好问", "📝", "积分记录达到50条", recordCount >= 50, recordCount, 50));
        badges.add(BadgeVO.of("record_100", "积分类比", "📚", "积分记录达到100条", recordCount >= 100, recordCount, 100));

        // 统计已获得徽章数
        long achievedCount = badges.stream().filter(BadgeVO::isAchieved).count();

        // 组装返回值
        AchievementVO vo = new AchievementVO();
        vo.setStudentId(studentId);
        vo.setTotalScore(totalScore);
        vo.setLevelName(levelInfo.name);
        vo.setLevelIcon(levelInfo.icon);
        vo.setNextLevelName(levelInfo.nextName);
        vo.setNextLevelScore(levelInfo.nextScore);
        vo.setLevelProgress(levelInfo.progress);
        vo.setBadges(badges);
        vo.setAchievedCount((int) achievedCount);
        vo.setTotalCount(badges.size());

        return vo;
    }

    /**
     * 根据总分确定等级信息
     */
    private LevelInfo computeLevel(Integer totalScore) {
        String name, icon, nextName;
        Integer nextScore, currentLower, progress;

        if (totalScore < 0) {
            name = LEVEL_NOOB;
            icon = ICON_NOOB;
            currentLower = Integer.MIN_VALUE;
            nextName = LEVEL_NORMAL;
            nextScore = 0;
            // 对于负分，进度从0开始算
            progress = 0;
        } else if (totalScore < 50) {
            name = LEVEL_NORMAL;
            icon = ICON_NORMAL;
            currentLower = 0;
            nextName = LEVEL_EXCELLENT;
            nextScore = 50;
            progress = computeProgress(totalScore, currentLower, nextScore);
        } else if (totalScore < 100) {
            name = LEVEL_EXCELLENT;
            icon = ICON_EXCELLENT;
            currentLower = 50;
            nextName = LEVEL_EXPERT;
            nextScore = 100;
            progress = computeProgress(totalScore, currentLower, nextScore);
        } else if (totalScore < 200) {
            name = LEVEL_EXPERT;
            icon = ICON_EXPERT;
            currentLower = 100;
            nextName = LEVEL_STAR;
            nextScore = 200;
            progress = computeProgress(totalScore, currentLower, nextScore);
        } else if (totalScore < 500) {
            name = LEVEL_STAR;
            icon = ICON_STAR;
            currentLower = 200;
            nextName = LEVEL_KING;
            nextScore = 500;
            progress = computeProgress(totalScore, currentLower, nextScore);
        } else {
            name = LEVEL_KING;
            icon = ICON_KING;
            currentLower = 500;
            nextName = null;
            nextScore = null;
            progress = 100;
        }

        return new LevelInfo(name, icon, nextName, nextScore, progress);
    }

    /**
     * 计算进度百分比
     */
    private int computeProgress(int current, int lower, int upper) {
        if (upper <= lower) {
            return 100;
        }
        int p = (int) (((current - lower) * 100L) / (upper - lower));
        return Math.min(100, Math.max(0, p));
    }

    /**
     * 计算连续加分天数（从今天往前算）
     */
    private int computeConsecutivePositiveDays(List<ScoreRecord> records) {
        if (records == null || records.isEmpty()) {
            return 0;
        }

        // 过滤出加分记录，提取日期集合
        Set<LocalDate> positiveDays = records.stream()
                .filter(r -> r.getScoreChange() != null && r.getScoreChange() > 0)
                .map(r -> r.getCreateTime().toLocalDate())
                .collect(Collectors.toSet());

        // 从今天往前逐天检查
        LocalDate today = LocalDate.now();
        int count = 0;
        LocalDate checkDate = today;
        // 最多检查365天，避免无限循环
        for (int i = 0; i < 365; i++) {
            if (positiveDays.contains(checkDate)) {
                count++;
                checkDate = checkDate.minusDays(1);
            } else {
                break;
            }
        }
        return count;
    }

    /**
     * 计算单次最高加分
     */
    private int computeMaxSingleScore(List<ScoreRecord> records) {
        if (records == null || records.isEmpty()) {
            return 0;
        }
        return records.stream()
                .filter(r -> r.getScoreChange() != null && r.getScoreChange() > 0)
                .mapToInt(ScoreRecord::getScoreChange)
                .max()
                .orElse(0);
    }

    /**
     * 判断是否获得进步之星
     * 最近7天加分 > 历史日均增长 × 7，且学生创建时间 >= 8天
     */
    private boolean computeProgressStar(List<ScoreRecord> records, Student student) {
        if (student.getCreateTime() == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        long aliveDays = java.time.temporal.ChronoUnit.DAYS.between(student.getCreateTime().toLocalDate(), today);
        if (aliveDays < 8) {
            return false;
        }
        int recentGain = computeRecent7DaysGain(records);
        double avgDaily = computeAvgDailyGain(student);
        return recentGain > avgDaily * 7;
    }

    /**
     * 计算最近7天总加分
     */
    private int computeRecent7DaysGain(List<ScoreRecord> records) {
        if (records == null || records.isEmpty()) {
            return 0;
        }
        LocalDate threshold = LocalDate.now().minusDays(7);
        return records.stream()
                .filter(r -> r.getCreateTime() != null && !r.getCreateTime().toLocalDate().isBefore(threshold))
                .filter(r -> r.getScoreChange() != null && r.getScoreChange() > 0)
                .mapToInt(ScoreRecord::getScoreChange)
                .sum();
    }

    /**
     * 计算历史日均增长
     */
    private double computeAvgDailyGain(Student student) {
        if (student.getCreateTime() == null) {
            return 0;
        }
        long aliveDays = java.time.temporal.ChronoUnit.DAYS.between(student.getCreateTime().toLocalDate(), LocalDate.now());
        if (aliveDays <= 0) {
            return 0;
        }
        int totalScore = student.getTotalScore() != null ? student.getTotalScore() : 0;
        return Math.max(0, totalScore) / (double) aliveDays;
    }

    /**
     * 等级信息内部类
     */
    private static class LevelInfo {
        final String name;
        final String icon;
        final String nextName;
        final Integer nextScore;
        final Integer progress;

        LevelInfo(String name, String icon, String nextName, Integer nextScore, Integer progress) {
            this.name = name;
            this.icon = icon;
            this.nextName = nextName;
            this.nextScore = nextScore;
            this.progress = progress;
        }
    }
}
