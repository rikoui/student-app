package com.pers.aiday01.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pers.aiday01.common.result.Result;
import com.pers.aiday01.dto.ScoreChangeReqDTO;
import com.pers.aiday01.service.ScoreRecordService;
import com.pers.aiday01.vo.ScoreRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 积分管理控制器
 */
@RestController
@RequestMapping("/api/score")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreRecordService scoreRecordService;

    @PostMapping("/change")
    public Result<Void> changeScore(@RequestBody ScoreChangeReqDTO dto) {
        scoreRecordService.changeScore(dto);
        return Result.success();
    }

    @GetMapping("/history")
    public Result<Page<ScoreRecordVO>> getHistory(
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(scoreRecordService.getScoreHistory(studentId, pageNum, pageSize));
    }

    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getTrend(
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "30") Integer days) {
        return Result.success(scoreRecordService.getTrend(studentId, days));
    }

    @GetMapping("/random")
    public Result<ScoreRecordVO> randomPick(@RequestParam(required = false) String className) {
        return Result.success(scoreRecordService.randomPick(className));
    }
}
