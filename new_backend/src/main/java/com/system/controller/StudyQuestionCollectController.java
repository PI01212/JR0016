package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.QuestionCollect.QuestionCollectDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StudyQuestionCollectService;
import com.system.utils.AuthUtils;
import com.system.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/question/collect")
public class StudyQuestionCollectController {

    @Autowired
    private StudyQuestionCollectService collectService;


    // 1. 获取我的收藏列表
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult getMyList(@RequestHeader("Authorization") String authHeader,
                                    @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return collectService.getMyCollectList(userId, pageNum, pageSize);
        } catch (Exception e) {
            log.error("获取收藏列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 2. 添加收藏
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult add(@RequestHeader("Authorization") String authHeader,
                              @RequestBody @Valid QuestionCollectDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return collectService.addCollect(dto, userId);
        } catch (Exception e) {
            log.error("添加收藏出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 3. 取消收藏
    @PostMapping("/remove") // 或者使用 @DeleteMapping
    @RequireAuth
    public ResponseResult remove(@RequestHeader("Authorization") String authHeader,
                                 @RequestBody @Valid QuestionCollectDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return collectService.removeCollect(dto, userId);
        } catch (Exception e) {
            log.error("取消收藏出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 4. 检查是否收藏 (用于前端初始化按钮状态)
    @GetMapping("/check")
    @RequireAuth
    public ResponseResult check(@RequestHeader("Authorization") String authHeader,
                                @RequestParam Long studyQuestionId) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return collectService.checkCollectStatus(studyQuestionId, userId);
        } catch (Exception e) {
            log.error("检查收藏状态出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

}