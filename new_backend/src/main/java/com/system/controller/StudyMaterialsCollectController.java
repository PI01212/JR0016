package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.Collect.CollectRequestDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StudyMaterialsCollectService;
import com.system.utils.AuthUtils;
import com.system.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/collect")
public class StudyMaterialsCollectController {

    @Autowired
    private StudyMaterialsCollectService collectService;

    @Autowired
    private JwtUtil jwtUtil;

    // 获取收藏列表
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult getCollectList(@RequestHeader("Authorization") String authHeader,
                                         @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                         @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return collectService.getCollectList(userId, pageNum, pageSize);
        } catch (Exception e) {
            log.error("获取收藏列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 收藏
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult addCollect(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody @Valid CollectRequestDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return collectService.collect(dto, userId);
        } catch (Exception e) {
            log.error("收藏操作出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 取消收藏
    @PostMapping("/remove") // 或者用 @DeleteMapping
    @RequireAuth
    public ResponseResult removeCollect(@RequestHeader("Authorization") String authHeader,
                                        @RequestBody @Valid CollectRequestDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return collectService.unCollect(dto, userId);
        } catch (Exception e) {
            log.error("取消收藏操作出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 检查是否收藏 (常用于进入详情页时初始化按钮状态)
    @GetMapping("/check")
    @RequireAuth
    public ResponseResult checkStatus(@RequestHeader("Authorization") String authHeader,
                                      @RequestParam Long studyMaterialsId) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return collectService.checkCollectStatus(studyMaterialsId, userId);
        } catch (Exception e) {
            log.error("检查收藏状态出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

}