package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Plan.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyMaterials;
import com.system.entity.StudyPlan;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StudyPlanMapper;
import com.system.service.StudyMaterialsService;
import com.system.service.StudyPlanService;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service("studyPlanService")
public class StudyPlanServiceImpl extends ServiceImpl<StudyPlanMapper, StudyPlan> implements StudyPlanService {

    @Autowired
    private StudyMaterialsService studyMaterialsService;

    @Override
    @Transactional
    public ResponseResult addToPlan(AddPlanDTO dto, Long userId) {
        if (dto.getStudyMaterialsId() == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        // 1. 校验资料是否存在且已上架
        StudyMaterials material = studyMaterialsService.getById(dto.getStudyMaterialsId());
        if (material == null || !material.getStatus().equals(1)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "资料不存在或未上架");
        }

        StudyPlan plan = new StudyPlan();
        plan.setUserId(userId);
        plan.setStudyMaterialsId(dto.getStudyMaterialsId());
        plan.setStatus(0); // 默认学习中
        plan.setProgress(0);
        plan.setCreateTime(LocalDateTime.now());

        // 如果用户没传计划名，默认使用资料标题
        if (!StringUtils.hasText(dto.getPlanName())) {
            plan.setPlanName(material.getTitle());
        } else {
            plan.setPlanName(dto.getPlanName());
        }

        try {
            boolean saved = this.save(plan);
            if (saved) {
                return ResponseResult.okResult("成功加入学习计划");
            } else {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
            }
        } catch (DuplicateKeyException e) {
            log.info("用户 {} 重复添加资料 {} 到计划", userId, dto.getStudyMaterialsId());
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "该资料已在您的学习计划中");
        } catch (Exception e) {
            log.error("添加计划失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResponseResult getMyPlanList(Long userId, Integer pageNum, Integer pageSize) {
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }

        int current = pageNum != null ? pageNum : 1;
        int size = pageSize != null ? pageSize : 10;

        // 1. 查询计划表
        Page<StudyPlan> planPage = new Page<>(current, size);
        LambdaQueryWrapper<StudyPlan> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyPlan::getUserId, userId)
                .orderByDesc(StudyPlan::getCreateTime);

        Page<StudyPlan> pageResult = this.page(planPage, queryWrapper);
        List<StudyPlan> plans = pageResult.getRecords();

        if (CollectionUtils.isEmpty(plans)) {
            return ResponseResult.okResult(new PageVo(new ArrayList<>(), 0));
        }

        // 2. 提取资料ID列表
        List<Long> materialIds = plans.stream()
                .map(StudyPlan::getStudyMaterialsId)
                .collect(Collectors.toList());

        // 3. 查询资料详情
        LambdaQueryWrapper<StudyMaterials> mWrapper = new LambdaQueryWrapper<>();
        mWrapper.in(StudyMaterials::getId, materialIds);
        List<StudyMaterials> materials = studyMaterialsService.list(mWrapper);

        // 4. 组装返回结果 (将资料信息合并到计划对象中返回，或者构建一个VO)
        // 这里为了简单，直接返回 Plan 列表，前端可以根据 ID 自行匹配，或者后端构建 VO
        // 最佳实践是构建 VO: PlanVO { planInfo, materialInfo }
        // 此处演示直接返回 Plan 列表，实际建议返回 VO

        // 简单映射：把资料标题塞进 planName 备用，或者前端自己关联
        // 严谨做法：构建 VO 列表
        List<Map<String, Object>> voList = new ArrayList<>();
        Map<Long, StudyMaterials> materialMap = materials.stream()
                .collect(Collectors.toMap(StudyMaterials::getId, m -> m));

        for (StudyPlan plan : plans) {
            StudyMaterials mat = materialMap.get(plan.getStudyMaterialsId());
            // 如果资料被删除了，mat 为 null，可以选择过滤掉或显示"资料已失效"
            if (mat != null) {
                voList.add(Map.of(
                        "planId", plan.getId(),
                        "planName", plan.getPlanName(),
                        "status", plan.getStatus(),
                        "progress", plan.getProgress(),
                        "createTime", plan.getCreateTime(),
                        "materialId", mat.getId(),
                        "materialTitle", mat.getTitle(),
                        "materialCover", mat.getContent() // 假设 content 里有封面或摘要
                ));
            }
        }

        PageVo pageVo = new PageVo(voList, pageResult.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    @Transactional
    public ResponseResult updateProgress(UpdateProgressDTO dto, Long userId) {
        if (dto.getPlanId() == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyPlan plan = getById(dto.getPlanId());
        if (plan == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        // 权限校验：只能更新自己的计划
        if (!plan.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }

        plan.setProgress(dto.getProgress());
        plan.setUpdateTime(LocalDateTime.now());

        // 如果进度达到100，自动标记为完成 (可选业务逻辑)
        if (dto.getProgress() >= 100) {
            plan.setStatus(1);
        } else if (dto.getStatus() != null) {
            plan.setStatus(dto.getStatus());
        }

        updateById(plan);
        return ResponseResult.okResult("进度更新成功");
    }

    @Override
    @Transactional
    public ResponseResult removeFromPlan(Long planId, Long userId) {
        if (planId == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyPlan plan = getById(planId);
        if (plan == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        if (!plan.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }

        removeById(planId);
        return ResponseResult.okResult("已从计划中移除");
    }

    @Override
    public ResponseResult checkInPlan(Long studyMaterialsId, Long userId) {
        if (studyMaterialsId == null || userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        LambdaQueryWrapper<StudyPlan> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyPlan::getUserId, userId)
                .eq(StudyPlan::getStudyMaterialsId, studyMaterialsId);

        long count = this.count(queryWrapper);
        return ResponseResult.okResult(count > 0);
    }
}