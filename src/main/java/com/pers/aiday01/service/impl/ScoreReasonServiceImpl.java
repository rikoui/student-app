package com.pers.aiday01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pers.aiday01.common.exception.BusinessException;
import com.pers.aiday01.common.result.ResultCode;
import com.pers.aiday01.dto.ScoreReasonReqDTO;
import com.pers.aiday01.entity.ScoreReason;
import com.pers.aiday01.mapper.ScoreReasonMapper;
import com.pers.aiday01.service.ScoreReasonService;
import com.pers.aiday01.vo.ScoreReasonVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 加减分原因服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreReasonServiceImpl extends ServiceImpl<ScoreReasonMapper, ScoreReason>
        implements ScoreReasonService {

    @Override
    public void addReason(ScoreReasonReqDTO dto) {
        if (!StringUtils.hasText(dto.getReasonText())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "原因文本不能为空");
        }
        ScoreReason reason = new ScoreReason();
        BeanUtils.copyProperties(dto, reason);
        if (reason.getReasonType() == null) reason.setReasonType(1);
        if (reason.getSortOrder() == null) reason.setSortOrder(0);
        this.save(reason);
        log.info("添加加减分原因: {}", dto.getReasonText());
    }

    @Override
    public void updateReason(Long id, ScoreReasonReqDTO dto) {
        ScoreReason reason = this.getById(id);
        if (reason == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "原因不存在");
        }
        if (StringUtils.hasText(dto.getReasonText())) reason.setReasonText(dto.getReasonText());
        if (dto.getReasonType() != null) reason.setReasonType(dto.getReasonType());
        if (dto.getScoreValue() != null) reason.setScoreValue(dto.getScoreValue());
        if (dto.getSortOrder() != null) reason.setSortOrder(dto.getSortOrder());
        this.updateById(reason);
        log.info("更新加减分原因: id={}", id);
    }

    @Override
    public void deleteReason(Long id) {
        ScoreReason reason = this.getById(id);
        if (reason == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "原因不存在");
        }
        this.removeById(id);
        log.info("删除加减分原因: id={}", id);
    }

    @Override
    public List<ScoreReasonVO> listReasons() {
        LambdaQueryWrapper<ScoreReason> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ScoreReason::getSortOrder);
        return this.list(wrapper).stream().map(this::toVO).collect(Collectors.toList());
    }

    private ScoreReasonVO toVO(ScoreReason reason) {
        ScoreReasonVO vo = new ScoreReasonVO();
        BeanUtils.copyProperties(reason, vo);
        return vo;
    }
}
