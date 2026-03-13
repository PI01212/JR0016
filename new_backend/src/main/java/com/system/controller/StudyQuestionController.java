package com.system.controller;
import com.system.annotation.RequireAuth;
import com.system.dto.Question.*;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StudyQuestionService;
import com.system.utils.AuthUtils;
import com.system.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/question")
public class StudyQuestionController {

    @Autowired
    private StudyQuestionService questionService;

    // --- 列表查询 ---

    // 1. 获取已上架的问题列表 (普通用户可见，只能查 status=1)
    @GetMapping("/list/published")
    public ResponseResult getPublishedList(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                           @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                           @RequestParam(required = false) String title) {
        try {
            QuestionListDTO dto = new QuestionListDTO();
            dto.setPageNum(pageNum);
            dto.setPageSize(pageSize);
            dto.setTitle(title);
            return questionService.getPublishedQuestionList(dto);
        } catch (Exception e) {
            log.error("获取已上架问题列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 2. 获取所有状态的问题列表 (管理员专用，需登录)
    @GetMapping("/list/all")
    @RequireAuth
    public ResponseResult getAllList(@RequestHeader("Authorization") String authHeader,
                                     @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                     @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                     @RequestParam(required = false) String title) {
        try {
            // 这里可以顺便校验一下当前用户是否是管理员角色，省略校验逻辑
            QuestionListDTO dto = new QuestionListDTO();
            dto.setPageNum(pageNum);
            dto.setPageSize(pageSize);
            dto.setTitle(title);
            return questionService.getAllQuestionList(dto);
        } catch (Exception e) {
            log.error("获取所有问题列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // --- 增删改 ---

    // 新增问题 (默认状态 0)
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult add(@RequestHeader("Authorization") String authHeader,
                              @RequestBody @Valid AddQuestionDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return questionService.addQuestion(dto, userId);
        } catch (Exception e) {
            log.error("新增问题出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 修改问题
    @PatchMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestHeader("Authorization") String authHeader,
                                 @RequestBody @Valid UpdateQuestionDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return questionService.updateQuestion(dto, userId);
        } catch (Exception e) {
            log.error("修改问题出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 删除问题
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public ResponseResult delete(@RequestHeader("Authorization") String authHeader,
                                 @PathVariable Long id) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return questionService.deleteQuestion(id, userId);
        } catch (Exception e) {
            log.error("删除问题出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // --- 审核 (管理员功能) ---
    @PostMapping("/audit")
    @RequireAuth
    public ResponseResult audit(@RequestHeader("Authorization") String authHeader,
                                @RequestParam Long id,
                                @RequestParam Integer status) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            // 实际项目中应在此处校验 adminId 是否有管理员角色
            return questionService.auditQuestion(id, status, userId);
        } catch (Exception e) {
            log.error("审核问题出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }


}