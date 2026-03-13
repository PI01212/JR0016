package com.system.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Collect.CollectRequestDTO;
import com.system.dto.Collect.CollectStatusDTO;
import com.system.entity.ResponseResult;
import com.system.entity.StudyMaterialsCollect;

import java.util.List;

public interface StudyMaterialsCollectService extends IService<StudyMaterialsCollect> {

    /**
     * 获取用户的收藏列表 (返回资料详情还是仅ID？通常返回资料详情列表)
     * 这里为了通用，返回分页的资料列表（需要关联查询 StudyMaterials 表）
     * 如果只需 ID 列表，可简化
     */
    ResponseResult getCollectList(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 收藏资料
     */
    ResponseResult collect(CollectRequestDTO dto, Long userId);

    /**
     * 取消收藏
     */
    ResponseResult unCollect(CollectRequestDTO dto, Long userId);

    /**
     * 检查是否已收藏
     */
    ResponseResult checkCollectStatus(Long studyMaterialsId, Long userId);
}