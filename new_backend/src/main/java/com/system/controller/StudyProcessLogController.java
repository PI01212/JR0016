package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.Log.*;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StudyProcessLogService;
import com.system.utils.AuthUtils;
import com.system.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/study-log")
public class StudyProcessLogController {
    @Autowired
    private StudyProcessLogService processLogService;

    // 1. 创建记录
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult add(@RequestHeader("Authorization") String authHeader,
                              @RequestBody @Valid AddLogDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return processLogService.createLog(dto, userId);
        } catch (Exception e) {
            log.error("创建学习记录失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 2. 获取列表 (支持通过 URL 参数筛选 materialId)
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult getList(@RequestHeader("Authorization") String authHeader,
                                  @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                  @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                  @RequestParam(required = false) Long materialId) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            LogListDTO dto = new LogListDTO();
            dto.setPageNum(pageNum);
            dto.setPageSize(pageSize);
            dto.setMaterialId(materialId);
            // userId 由 Service 内部从 currentUserId 获取，保证安全
            return processLogService.getLogList(dto, userId);
        } catch (Exception e) {
            log.error("获取学习记录列表失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 3. 获取详情
    @GetMapping("/{id}")
    @RequireAuth
    public ResponseResult getDetail(@RequestHeader("Authorization") String authHeader,
                                    @PathVariable Long id) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return processLogService.getLogDetail(id, userId);
        } catch (Exception e) {
            log.error("获取学习记录详情失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 4. 编辑记录
    @PutMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestHeader("Authorization") String authHeader,
                                 @RequestBody @Valid UpdateLogDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return processLogService.updateLog(dto, userId);
        } catch (Exception e) {
            log.error("更新学习记录失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 5. 删除记录
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public ResponseResult delete(@RequestHeader("Authorization") String authHeader,
                                 @PathVariable Long id) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return processLogService.deleteLog(id, userId);
        } catch (Exception e) {
            log.error("删除学习记录失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

}