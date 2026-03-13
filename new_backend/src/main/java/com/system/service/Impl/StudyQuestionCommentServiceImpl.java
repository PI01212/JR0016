package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Collect.AddCommentDTO;
import com.system.dto.Collect.CommentListDTO;
import com.system.entity.ResponseResult;
import com.system.entity.StudyQuestionComment;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StudyQuestionCommentMapper;
import com.system.service.StudyQuestionCommentService;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service("studyQuestionCommentService")
public class StudyQuestionCommentServiceImpl extends ServiceImpl<StudyQuestionCommentMapper, StudyQuestionComment> implements StudyQuestionCommentService {

    @Override
    @Transactional
    public ResponseResult addComment(AddCommentDTO dto, Long userId) {
        if (dto.getStudyQuestionId() == null || !StringUtils.hasText(dto.getComment())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyQuestionComment comment = new StudyQuestionComment();
        comment.setStudyQuestionId(dto.getStudyQuestionId());
        comment.setUserId(userId);
        comment.setComment(dto.getComment().trim());
        comment.setCreateTime(LocalDateTime.now());

        boolean saved = save(comment);
        if (saved) {
            return ResponseResult.okResult("回答成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional
    public ResponseResult deleteComment(Long commentId, Long currentUserId) {
        if (commentId == null || currentUserId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        // 1. 先查询评论详情
        StudyQuestionComment existingComment = getById(commentId);
        if (existingComment == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "评论不存在");
        }

        // 2. 【核心逻辑】校验是否为评论者本人
        if (!existingComment.getUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "只能删除自己的评论");
        }

        // 3. 执行删除
        boolean removed = removeById(commentId);
        return removed ? ResponseResult.okResult("删除成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult getCommentList(CommentListDTO dto) {
        if (dto.getStudyQuestionId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND, "缺少问题ID");
        }

        Integer currentPage = dto.getPageNum() != null ? dto.getPageNum() : 1;
        Integer pageSize = dto.getPageSize() != null ? dto.getPageSize() : 20; // 评论通常每页多一些

        Page<StudyQuestionComment> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<StudyQuestionComment> queryWrapper = new LambdaQueryWrapper<>();

        // 必须条件：指定问题ID
        queryWrapper.eq(StudyQuestionComment::getStudyQuestionId, dto.getStudyQuestionId());

        // 排序：按创建时间正序（像聊天楼一样）或倒序（最新在前），这里选正序
        queryWrapper.orderByAsc(StudyQuestionComment::getCreateTime);

        page(page, queryWrapper);

        List<StudyQuestionComment> records = page.getRecords();
        PageVo pageVo = new PageVo(records, page.getTotal());

        return ResponseResult.okResult(pageVo);
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult adminDelete(Long id) {
        // 1. 参数校验
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND, "评论ID不能为空");
        }

        // 2. 查询评论是否存在 (可选但推荐，为了返回更友好的错误信息)
        StudyQuestionComment existingComment = getById(id);
        if (existingComment == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "该评论不存在或已被删除");
        }

        // 3. 执行删除
        // 管理员拥有最高权限，无需校验 userId 是否匹配，直接删除
        boolean removed = removeById(id);

        if (removed) {
            // 可以在这里添加日志记录，记录哪个管理员删除了哪条评论
            log.info("管理员删除了评论，评论ID: {}, 所属问题ID: {}", id, existingComment.getStudyQuestionId());
            return ResponseResult.okResult("删除成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除失败，请稍后重试");
        }
    }
    @Override
    public ResponseResult getAllCommentsForAdmin(CommentListDTO dto) {
        // 1. 设置默认分页参数
        Integer currentPage = dto.getPageNum() != null ? dto.getPageNum() : 1;
        Integer pageSize = dto.getPageSize() != null ? dto.getPageSize() : 20;

        Page<StudyQuestionComment> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<StudyQuestionComment> queryWrapper = new LambdaQueryWrapper<>();

        // 2. 动态构建查询条件

        // 如果传了问题ID，则按问题ID筛选
        if (dto.getStudyQuestionId() != null) {
            queryWrapper.eq(StudyQuestionComment::getStudyQuestionId, dto.getStudyQuestionId());
        }

//        // 如果传了用户ID，则按用户ID筛选 (管理员特有功能)
//        if (dto.getUserId() != null) {
//            queryWrapper.eq(StudyQuestionComment::getUserId, dto.getUserId());
//        }

        // 3. 排序：默认按创建时间倒序，方便管理员看到最新的评论
        queryWrapper.orderByDesc(StudyQuestionComment::getCreateTime);

        // 4. 执行分页查询
        page(page, queryWrapper);

        List<StudyQuestionComment> records = page.getRecords();
        PageVo pageVo = new PageVo(records, page.getTotal());

        return ResponseResult.okResult(pageVo);
    }
}