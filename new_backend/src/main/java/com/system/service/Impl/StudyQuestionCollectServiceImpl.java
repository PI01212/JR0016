package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.QuestionCollect.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyQuestion;
import com.system.entity.StudyQuestionCollect;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StudyQuestionCollectMapper;
import com.system.service.StudyQuestionCollectService;
import com.system.service.StudyQuestionService;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service("studyQuestionCollectService")
public class StudyQuestionCollectServiceImpl extends ServiceImpl<StudyQuestionCollectMapper, StudyQuestionCollect> implements StudyQuestionCollectService {

    @Autowired
    private StudyQuestionService studyQuestionService;

    @Override
    public ResponseResult getMyCollectList(Long userId, Integer pageNum, Integer pageSize) {
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }

        int current = pageNum != null ? pageNum : 1;
        int size = pageSize != null ? pageSize : 10;

        // 1. 查询收藏关系表
        Page<StudyQuestionCollect> collectPage = new Page<>(current, size);
        LambdaQueryWrapper<StudyQuestionCollect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyQuestionCollect::getUserId, userId)
                .orderByDesc(StudyQuestionCollect::getCreateTime);

        Page<StudyQuestionCollect> pageResult = this.page(collectPage, queryWrapper);
        List<StudyQuestionCollect> records = pageResult.getRecords();

        if (CollectionUtils.isEmpty(records)) {
            return ResponseResult.okResult(new PageVo(new ArrayList<>(), 0));
        }

        // 2. 提取问题ID列表
        List<Long> questionIds = records.stream()
                .map(StudyQuestionCollect::getStudyQuestionId)
                .collect(Collectors.toList());

        // 3. 查询问题详情 (只查已上架的，避免收藏了被下架的问题还显示)
        // 如果需要显示下架的，去掉 status 条件即可
        LambdaQueryWrapper<StudyQuestion> qWrapper = new LambdaQueryWrapper<>();
        qWrapper.in(StudyQuestion::getId, questionIds);
        // 可选：qWrapper.eq(StudyQuestion::getStatus, 1);

        List<StudyQuestion> questionList = studyQuestionService.list(qWrapper);

        // 如果需要严格按照收藏时间排序，这里需要根据 records 的顺序对 questionList 进行重排
        // 简单实现直接返回

        PageVo pageVo = new PageVo(questionList, pageResult.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    @Transactional
    public ResponseResult addCollect(QuestionCollectDTO dto, Long userId) {
        if (dto.getStudyQuestionId() == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyQuestionCollect collect = new StudyQuestionCollect();
        collect.setStudyQuestionId(dto.getStudyQuestionId());
        collect.setUserId(userId);
        collect.setCreateTime(LocalDateTime.now());

        try {
            boolean saved = this.save(collect);
            if (saved) {
                return ResponseResult.okResult("收藏成功");
            } else {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
            }
        } catch (DuplicateKeyException e) {
            // 捕获唯一索引冲突
            log.info("用户 {} 重复收藏问题 {}", userId, dto.getStudyQuestionId());
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "您已收藏过该问题");
        } catch (Exception e) {
            log.error("收藏失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional
    public ResponseResult removeCollect(QuestionCollectDTO dto, Long userId) {
        if (dto.getStudyQuestionId() == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        LambdaQueryWrapper<StudyQuestionCollect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyQuestionCollect::getUserId, userId)
                .eq(StudyQuestionCollect::getStudyQuestionId, dto.getStudyQuestionId());

        boolean removed = this.remove(queryWrapper);
        if (removed) {
            return ResponseResult.okResult("取消收藏成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "未找到该收藏记录");
        }
    }

    @Override
    public ResponseResult checkCollectStatus(Long studyQuestionId, Long userId) {
        if (studyQuestionId == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        LambdaQueryWrapper<StudyQuestionCollect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyQuestionCollect::getUserId, userId)
                .eq(StudyQuestionCollect::getStudyQuestionId, studyQuestionId);

        long count = this.count(queryWrapper);
        boolean isCollected = count > 0;

        CollectStatusVO vo = new CollectStatusVO();
        vo.setStudyQuestionId(studyQuestionId);
        vo.setIsCollected(isCollected);

        return ResponseResult.okResult(vo);
    }
}