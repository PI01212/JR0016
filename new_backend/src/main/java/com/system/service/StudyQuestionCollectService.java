package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.QuestionCollect.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyQuestionCollect;

public interface StudyQuestionCollectService extends IService<StudyQuestionCollect> {

    /**
     * 获取用户的收藏列表 (返回问题详情列表)
     */
    ResponseResult getMyCollectList(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 添加收藏
     */
    ResponseResult addCollect(QuestionCollectDTO dto, Long userId);

    /**
     * 取消收藏
     */
    ResponseResult removeCollect(QuestionCollectDTO dto, Long userId);

    /**
     * 判断用户是否已收藏
     */
    ResponseResult checkCollectStatus(Long studyQuestionId, Long userId);
}