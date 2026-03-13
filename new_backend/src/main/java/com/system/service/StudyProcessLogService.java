package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Log.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyProcessLog;

public interface StudyProcessLogService extends IService<StudyProcessLog> {

    /**
     * 创建学习记录
     */
    ResponseResult createLog(AddLogDTO dto, Long userId);

    /**
     * 获取学生的学习记录列表 (支持通过 userId 或 materialId 筛选)
     */
    ResponseResult getLogList(LogListDTO dto, Long currentUserId);

    /**
     * 获取单条记录详情 (校验权限)
     */
    ResponseResult getLogDetail(Long logId, Long currentUserId);

    /**
     * 编辑学习记录 (只能编辑自己的)
     */
    ResponseResult updateLog(UpdateLogDTO dto, Long currentUserId);

    /**
     * 删除学习记录 (只能删除自己的)
     */
    ResponseResult deleteLog(Long logId, Long currentUserId);
}