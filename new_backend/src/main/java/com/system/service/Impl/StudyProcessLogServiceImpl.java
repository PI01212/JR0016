package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Log.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyProcessLog;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StudyProcessLogMapper;
import com.system.service.StudyProcessLogService;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service("studyProcessLogService")
public class StudyProcessLogServiceImpl extends ServiceImpl<StudyProcessLogMapper, StudyProcessLog> implements StudyProcessLogService {

    @Override
    @Transactional
    public ResponseResult createLog(AddLogDTO dto, Long userId) {
        if (!StringUtils.hasText(dto.getTitle()) || !StringUtils.hasText(dto.getContent())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "标题和内容不能为空");
        }

        StudyProcessLog logEntity = new StudyProcessLog();
        logEntity.setUserId(userId);
        logEntity.setTitle(dto.getTitle().trim());
        logEntity.setContent(dto.getContent().trim());
        logEntity.setDurationMinutes(dto.getDurationMinutes() != null ? dto.getDurationMinutes() : 0);
        logEntity.setFeedbackScore(dto.getFeedbackScore() != null ? dto.getFeedbackScore() : 5); // 默认5分
        logEntity.setCreateTime(LocalDateTime.now());
        logEntity.setUpdateTime(LocalDateTime.now());

        boolean saved = save(logEntity);
        return saved ? ResponseResult.okResult("记录成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult getLogList(LogListDTO dto, Long currentUserId) {
        int current = dto.getPageNum() != null ? dto.getPageNum() : 1;
        int size = dto.getPageSize() != null ? dto.getPageSize() : 10;

        Page<StudyProcessLog> page = new Page<>(current, size);
        LambdaQueryWrapper<StudyProcessLog> queryWrapper = new LambdaQueryWrapper<>();

        // 【核心安全】：默认只能查自己的数据
        // 如果是管理员角色，可以在这里放开 userId 的限制，但普通用户必须强制限制
        queryWrapper.eq(StudyProcessLog::getUserId, currentUserId);

        // 排序：按创建时间倒序，最新的在最前
        queryWrapper.orderByDesc(StudyProcessLog::getCreateTime);

        page(page, queryWrapper);
        List<StudyProcessLog> records = page.getRecords();

        // 如果需要脱敏或转换VO，可在此处理
        PageVo pageVo = new PageVo(records, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult getLogDetail(Long logId, Long currentUserId) {
        if (logId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyProcessLog logEntity = getById(logId);
        if (logEntity == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 权限校验：只能看自己的
        if (!logEntity.getUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }

        return ResponseResult.okResult(logEntity);
    }

    @Override
    @Transactional
    public ResponseResult updateLog(UpdateLogDTO dto, Long currentUserId) {
        if (dto.getId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyProcessLog existingLog = getById(dto.getId());
        if (existingLog == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 权限校验：只能改自己的
        if (!existingLog.getUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }

        // 更新字段 (只更新非空字段)
        if (StringUtils.hasText(dto.getTitle())) {
            existingLog.setTitle(dto.getTitle().trim());
        }
        if (StringUtils.hasText(dto.getContent())) {
            existingLog.setContent(dto.getContent().trim());
        }
        if (dto.getDurationMinutes() != null) {
            existingLog.setDurationMinutes(dto.getDurationMinutes());
        }
        if (dto.getFeedbackScore() != null) {
            existingLog.setFeedbackScore(dto.getFeedbackScore());
        }
        existingLog.setUpdateTime(LocalDateTime.now());

        boolean updated = updateById(existingLog);
        return updated ? ResponseResult.okResult("更新成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    @Transactional
    public ResponseResult deleteLog(Long logId, Long currentUserId) {
        if (logId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyProcessLog existingLog = getById(logId);
        if (existingLog == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 权限校验：只能删自己的
        if (!existingLog.getUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }

        boolean removed = removeById(logId);
        return removed ? ResponseResult.okResult("删除成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }
}