package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Question.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyQuestion;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StudyQuestionMapper;
import com.system.service.StudyQuestionService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service("studyQuestionService")
public class StudyQuestionServiceImpl extends ServiceImpl<StudyQuestionMapper, StudyQuestion> implements StudyQuestionService {

    @Override
    public ResponseResult getAllQuestionList(QuestionListDTO dto) {
        return queryQuestionList(dto, null); // status 为 null 表示不限制
    }

    @Override
    public ResponseResult getPublishedQuestionList(QuestionListDTO dto) {
        return queryQuestionList(dto, 1); // 强制限制 status = 1
    }

    /**
     * 通用查询逻辑
     * @param statusFilter 指定状态则过滤，null 则不过滤
     */
    private ResponseResult queryQuestionList(QuestionListDTO dto, Integer statusFilter) {
        Integer currentPage = dto.getPageNum() != null ? dto.getPageNum() : 1;
        Integer pageSize = dto.getPageSize() != null ? dto.getPageSize() : 10;

        Page<StudyQuestion> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<StudyQuestion> queryWrapper = new LambdaQueryWrapper<>();

        // 1. 标题模糊查询
        if (StringUtils.hasText(dto.getTitle())) {
            queryWrapper.like(StudyQuestion::getTitle, dto.getTitle().trim());
        }

        // 2. 可选：按创建者查询
        if (dto.getUserId() != null) {
            queryWrapper.eq(StudyQuestion::getUserId, dto.getUserId());
        }

        // 3. 状态过滤 (核心区别点)
        if (statusFilter != null) {
            queryWrapper.eq(StudyQuestion::getStatus, statusFilter);
        }

        // 4. 排序：默认按创建时间倒序
        queryWrapper.orderByDesc(StudyQuestion::getCreateTime);

        // 执行分页
        page(page, queryWrapper);

        List<StudyQuestion> records = page.getRecords();
        PageVo pageVo = new PageVo(records, page.getTotal());

        return ResponseResult.okResult(pageVo);
    }

    @Override
    @Transactional
    public ResponseResult addQuestion(AddQuestionDTO dto, Long userId) {
        if (!StringUtils.hasText(dto.getTitle()) || !StringUtils.hasText(dto.getContent())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "标题和内容不能为空");
        }

        StudyQuestion question = BeanCopyUtils.copyBean(dto, StudyQuestion.class);
        question.setUserId(userId);
        question.setStatus(0); // 【关键】默认状态为 0 (待审核)
        question.setCreateTime(LocalDateTime.now());
        question.setUpdateTime(LocalDateTime.now());

        boolean saved = save(question);
        if (saved) {
            return ResponseResult.okResult("提问成功，等待审核后显示");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional
    public ResponseResult updateQuestion(UpdateQuestionDTO dto, Long userId) {
        if (dto.getId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        // 先查询原数据，校验是否属于当前用户 (防止越权修改)
        StudyQuestion oldQuestion = getById(dto.getId());
        if (oldQuestion == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        if (!oldQuestion.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }

        StudyQuestion updateObj = BeanCopyUtils.copyBean(dto, StudyQuestion.class);
        updateObj.setUpdateTime(LocalDateTime.now());
        // 不允许直接通过此接口修改 status 和 userId

        // 如果标题或内容被修改，且原状态是已上架，可能需要重新变为待审核？
        // 业务策略：这里假设修改后保持原状态，或者你可以强制设为 0
        // updateObj.setStatus(0); // 如果需要修改后重新审核，解开此行

        boolean updated = updateById(updateObj);
        return updated ? ResponseResult.okResult() : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    @Transactional
    public ResponseResult deleteQuestion(Long id, Long userId) {
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyQuestion question = getById(id);
        if (question == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 权限校验：只有创建者可以删除 (或者管理员，视需求而定，这里仅校验创建者)
        if (!question.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }

        boolean removed = removeById(id);
        return removed ? ResponseResult.okResult() : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    @Transactional
    public ResponseResult auditQuestion(Long id, Integer status, Long adminId) {
        if (id == null || status == null || (!status.equals(1) && !status.equals(2))) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "状态只能是 1(上架) 或 2(下架)");
        }

        StudyQuestion question = getById(id);
        if (question == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        question.setStatus(status);
        question.setUpdateTime(LocalDateTime.now());
        updateById(question);

        return ResponseResult.okResult("审核操作成功");
    }
}