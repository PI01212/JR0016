package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Collect.CollectRequestDTO;
import com.system.dto.Collect.CollectStatusDTO;
import com.system.entity.ResponseResult;
import com.system.entity.StudyMaterials;
import com.system.entity.StudyMaterialsCollect;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StudyMaterialsCollectMapper;
import com.system.service.StudyMaterialsCollectService;
import com.system.service.StudyMaterialsService;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service("studyMaterialsCollectService")
public class StudyMaterialsCollectServiceImpl extends ServiceImpl<StudyMaterialsCollectMapper, StudyMaterialsCollect> implements StudyMaterialsCollectService {

    @Autowired
    private StudyMaterialsService studyMaterialsService;

    @Override
    public ResponseResult getCollectList(Long userId, Integer pageNum, Integer pageSize) {
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }

        int current = pageNum != null ? pageNum : 1;
        int size = pageSize != null ? pageSize : 10;

        // 1. 先查询收藏关系表，获取该用户收藏的 资料ID 列表
        Page<StudyMaterialsCollect> collectPage = new Page<>(current, size);
        LambdaQueryWrapper<StudyMaterialsCollect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyMaterialsCollect::getUserId, userId)
                .orderByDesc(StudyMaterialsCollect::getCreateTime);

        Page<StudyMaterialsCollect> pageResult = this.page(collectPage, queryWrapper);
        List<StudyMaterialsCollect> records = pageResult.getRecords();

        if (records.isEmpty()) {
            return ResponseResult.okResult(new PageVo(new ArrayList<>(), 0));
        }

        // 2. 提取 资料ID
        List<Long> materialIds = records.stream()
                .map(StudyMaterialsCollect::getStudyMaterialsId)
                .collect(Collectors.toList());

        // 3. 根据 ID 列表查询具体的资料详情 (StudyMaterials 表)
        // 注意：这里需要保证查询顺序与收藏顺序一致，或者前端不关心顺序
        // MyBatis-Plus in 查询不保证顺序，如果需要严格按收藏时间排序，可能需要联表查询或二次排序
        LambdaQueryWrapper<StudyMaterials> materialQuery = new LambdaQueryWrapper<>();
        materialQuery.in(StudyMaterials::getId, materialIds);
        // 只查询状态正常的资料 (可选)
        materialQuery.eq(StudyMaterials::getStatus, 1);

        List<StudyMaterials> materialList = studyMaterialsService.list(materialQuery);

        // 如果需要严格按收藏时间排序，这里需要根据 records 中的顺序对 materialList 进行重排
        // 简单起见，这里直接返回查到的列表

        PageVo pageVo = new PageVo(materialList, pageResult.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    @Transactional
    public ResponseResult collect(CollectRequestDTO dto, Long userId) {
        if (dto.getStudyMaterialsId() == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        Long materialId = dto.getStudyMaterialsId();

        // 尝试插入
        StudyMaterialsCollect collect = new StudyMaterialsCollect();
        collect.setStudyMaterialsId(materialId);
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
            // 捕获唯一索引冲突异常，说明已经收藏过了
            log.info("用户 {} 重复收藏资料 {}", userId, materialId);
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "您已经收藏过该资料了");
        } catch (Exception e) {
            log.error("收藏失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional
    public ResponseResult unCollect(CollectRequestDTO dto, Long userId) {
        if (dto.getStudyMaterialsId() == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        // 构建删除条件
        LambdaQueryWrapper<StudyMaterialsCollect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyMaterialsCollect::getUserId, userId)
                .eq(StudyMaterialsCollect::getStudyMaterialsId, dto.getStudyMaterialsId());

        boolean removed = this.remove(queryWrapper);
        if (removed) {
            return ResponseResult.okResult("取消收藏成功");
        } else {
            // 没删掉可能是因为本来就没收藏
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "未找到该收藏记录");
        }
    }

    @Override
    public ResponseResult checkCollectStatus(Long studyMaterialsId, Long userId) {
        if (studyMaterialsId == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        LambdaQueryWrapper<StudyMaterialsCollect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyMaterialsCollect::getUserId, userId)
                .eq(StudyMaterialsCollect::getStudyMaterialsId, studyMaterialsId);

        long count = this.count(queryWrapper);
        boolean isCollected = count > 0;

        CollectStatusDTO statusDTO = new CollectStatusDTO();
        statusDTO.setStudyMaterialsId(studyMaterialsId);
        statusDTO.setIsCollected(isCollected);

        return ResponseResult.okResult(statusDTO);
    }
}