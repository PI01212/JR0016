package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Question.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyQuestion;

public interface StudyQuestionService extends IService<StudyQuestion> {

    /**
     * 获取所有状态的问题列表 (管理员用)
     */
    ResponseResult getAllQuestionList(QuestionListDTO dto);

    /**
     * 获取已上架的问题列表 (用户前端用，只查 status=1)
     */
    ResponseResult getPublishedQuestionList(QuestionListDTO dto);

    /**
     * 新增问题 (默认状态 0)
     */
    ResponseResult addQuestion(AddQuestionDTO dto, Long userId);

    /**
     * 修改问题
     */
    ResponseResult updateQuestion(UpdateQuestionDTO dto, Long userId);

    /**
     * 删除问题
     */
    ResponseResult deleteQuestion(Long id, Long userId);

    /**
     * 审核问题 (修改状态) - 额外功能，供管理员使用
     */
    ResponseResult auditQuestion(Long id, Integer status, Long adminId);
}