package com.pers.aiday01.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pers.aiday01.dto.ScoreChangeReqDTO;
import com.pers.aiday01.vo.ScoreRecordVO;

import java.util.List;
import java.util.Map;

/**
 * 积分记录服务接口
 */
public interface ScoreRecordService {

    void changeScore(ScoreChangeReqDTO dto);

    Page<ScoreRecordVO> getScoreHistory(Long studentId, Integer pageNum, Integer pageSize);

    List<Map<String, Object>> getTrend(Long studentId, Integer days);

    ScoreRecordVO randomPick(String className);
}
