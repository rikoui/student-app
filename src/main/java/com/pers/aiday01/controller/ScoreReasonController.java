package com.pers.aiday01.controller;

import com.pers.aiday01.common.result.Result;
import com.pers.aiday01.dto.ScoreReasonReqDTO;
import com.pers.aiday01.service.ScoreReasonService;
import com.pers.aiday01.vo.ScoreReasonVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 加减分原因管理控制器
 */
@RestController
@RequestMapping("/api/reason")
@RequiredArgsConstructor
public class ScoreReasonController {

    private final ScoreReasonService scoreReasonService;

    @PostMapping("/add")
    public Result<Void> addReason(@RequestBody ScoreReasonReqDTO dto) {
        scoreReasonService.addReason(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateReason(@PathVariable Long id, @RequestBody ScoreReasonReqDTO dto) {
        scoreReasonService.updateReason(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteReason(@PathVariable Long id) {
        scoreReasonService.deleteReason(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<ScoreReasonVO>> listReasons() {
        return Result.success(scoreReasonService.listReasons());
    }
}
