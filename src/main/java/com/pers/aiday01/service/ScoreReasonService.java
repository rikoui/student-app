package com.pers.aiday01.service;

import com.pers.aiday01.dto.ScoreReasonReqDTO;
import com.pers.aiday01.vo.ScoreReasonVO;

import java.util.List;

/**
 * 加减分原因服务接口
 */
public interface ScoreReasonService {

    void addReason(ScoreReasonReqDTO dto);

    void updateReason(Long id, ScoreReasonReqDTO dto);

    void deleteReason(Long id);

    List<ScoreReasonVO> listReasons();
}
