package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.Plan.*;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StudyPlanService;
import com.system.utils.AuthUtils;
import com.system.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/plan")
public class StudyPlanController {

    @Autowired
    private StudyPlanService planService;

    @Autowired
    private JwtUtil jwtUtil;

    // 1. 添加资料到计划
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult add(@RequestHeader("Authorization") String authHeader,
                              @RequestBody @Valid AddPlanDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return planService.addToPlan(dto, userId);
        } catch (Exception e) {
            log.error("添加计划失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 2. 获取我的计划列表
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult getList(@RequestHeader("Authorization") String authHeader,
                                  @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                  @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return planService.getMyPlanList(userId, pageNum, pageSize);
        } catch (Exception e) {
            log.error("获取计划列表失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 3. 更新进度
    @PutMapping("/progress")
    @RequireAuth
    public ResponseResult updateProgress(@RequestHeader("Authorization") String authHeader,
                                         @RequestBody @Valid UpdateProgressDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return planService.updateProgress(dto, userId);
        } catch (Exception e) {
            log.error("更新进度失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 4. 移除计划
    @DeleteMapping("/remove/{id}")
    @RequireAuth
    public ResponseResult remove(@RequestHeader("Authorization") String authHeader,
                                 @PathVariable Long id) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return planService.removeFromPlan(id, userId);
        } catch (Exception e) {
            log.error("移除计划失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 5. 检查是否在计划中 (用于详情页按钮状态)
    @GetMapping("/check")
    @RequireAuth
    public ResponseResult check(@RequestHeader("Authorization") String authHeader,
                                @RequestParam Long studyMaterialsId) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return planService.checkInPlan(studyMaterialsId, userId);
        } catch (Exception e) {
            log.error("检查计划状态失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

}