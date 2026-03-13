package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.Collect.AddCommentDTO;
import com.system.dto.Collect.CommentListDTO;

import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StudyQuestionCommentService;
import com.system.utils.AuthUtils;
import com.system.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/comment")
public class StudyQuestionCommentController {

    @Autowired
    private StudyQuestionCommentService commentService;
    // 获取问题的评论列表 (无需登录也可查看，但如需显示用户信息可加 @RequireAuth)
    @GetMapping("/list")
    public ResponseResult getCommentList(@RequestParam Long studyQuestionId,
                                         @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                         @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        try {
            CommentListDTO dto = new CommentListDTO();
            dto.setStudyQuestionId(studyQuestionId);
            dto.setPageNum(pageNum);
            dto.setPageSize(pageSize);
            return commentService.getCommentList(dto);
        } catch (Exception e) {
            log.error("获取评论列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 添加评论 (必须登录)
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult addComment(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody @Valid AddCommentDTO dto) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return commentService.addComment(dto, userId);
        } catch (Exception e) {
            log.error("添加评论出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 删除评论 (必须登录，且只能删自己的)
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public ResponseResult deleteComment(@RequestHeader("Authorization") String authHeader,
                                        @PathVariable Long id) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return commentService.deleteComment(id, userId);
        } catch (Exception e) {
            log.error("删除评论出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    // 管理员删除评论
    @DeleteMapping("/adminDelete/{id}")
    @RequireAuth
    public ResponseResult adminDelete(@RequestHeader("Authorization") String authHeader,
                                        @PathVariable Long id) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            return commentService.adminDelete(id);
        } catch (Exception e) {
            log.error("删除评论出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    /**
     * 管理员获取所有评论列表
     * 支持按问题ID、用户ID筛选
     */
    @GetMapping("/admin/list")
    @RequireAuth // 确保只有登录的管理员能访问
    public ResponseResult adminGetAllComments(CommentListDTO dto) {
        try {
            // 这里也可以再次校验当前用户是否为“超级管理员”角色，如果系统有角色区分的话
            // Long adminId = AuthUtils.getCurrentUserId();

            return commentService.getAllCommentsForAdmin(dto);
        } catch (Exception e) {
            log.error("管理员获取评论列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}