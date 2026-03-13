package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Plan.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyPlan;

public interface StudyPlanService extends IService<StudyPlan> {

    /**
     * 添加资料到学习计划
     */
    ResponseResult addToPlan(AddPlanDTO dto, Long userId);

    /**
     * 获取用户的计划列表（包含资料详情）
     */
    ResponseResult getMyPlanList(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 更新学习进度/状态
     */
    ResponseResult updateProgress(UpdateProgressDTO dto, Long userId);

    /**
     * 从计划中移除（放弃或删除）
     */
    ResponseResult removeFromPlan(Long planId, Long userId);

    /**
     * 检查某资料是否已在用户的计划中
     */
    ResponseResult checkInPlan(Long studyMaterialsId, Long userId);
}