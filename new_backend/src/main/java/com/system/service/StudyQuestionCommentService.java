package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Collect.AddCommentDTO;
import com.system.dto.Collect.CommentListDTO;
import com.system.entity.ResponseResult;
import com.system.entity.StudyQuestionComment;

public interface StudyQuestionCommentService extends IService<StudyQuestionComment> {

    /**
     * 添加评论
     */
    ResponseResult addComment(AddCommentDTO dto, Long userId);

    /**
     * 删除评论 (只有评论者本人可以删除)
     */
    ResponseResult deleteComment(Long commentId, Long currentUserId);

    /**
     * 获取问题的评论列表
     */
    ResponseResult getCommentList(CommentListDTO dto);

    ResponseResult adminDelete(Long id);ResponseResult getAllCommentsForAdmin(CommentListDTO dto);

}