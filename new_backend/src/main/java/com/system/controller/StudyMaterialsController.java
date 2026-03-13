package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.StudyMaterial.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyMaterials;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StudyMaterialsService;
import com.system.utils.AuthUtils;
import com.system.utils.JwtUtil; // 假设你有这个工具类来获取当前用户ID
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/study")
@Validated
public class StudyMaterialsController {

    @Autowired
    private StudyMaterialsService studyMaterialsService;

    // 获取学习资料列表 (支持标题和内容搜索)
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult getMaterialList(@RequestHeader("Authorization") String authHeader,
                                          @RequestBody StudyMaterialListDTO listDTO) {
        try {
            return studyMaterialsService.getMaterialList(listDTO);
        } catch (Exception e) {
            log.error("获取学习资料列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取详情
    @GetMapping("/detail/{id}")
    public ResponseResult getMaterialDetail(@PathVariable Long id) {
        try {
            return studyMaterialsService.getMaterialDetail(id);
        } catch (Exception e) {
            log.error("获取学习资料详情出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 新增学习资料
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult addMaterial(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody @Valid AddStudyMaterialDTO dto) {
        try {
            // 从 Token 中获取当前登录用户 ID
            Long userId = AuthUtils.getCurrentUserId();
            return studyMaterialsService.addMaterial(dto, userId);
        } catch (Exception e) {
            log.error("新增学习资料出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 编辑学习资料
    @PatchMapping("/update")
    @RequireAuth
    public ResponseResult updateMaterial(@RequestHeader("Authorization") String authHeader,
                                         @RequestBody @Valid UpdateStudyMaterialDTO dto) {
        try {
            return studyMaterialsService.updateMaterial(dto);
        } catch (Exception e) {
            log.error("编辑学习资料出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 删除学习资料
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public ResponseResult deleteMaterial(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable Long id) {
        try {
            return studyMaterialsService.deleteMaterial(id);
        } catch (Exception e) {
            log.error("删除学习资料出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @GetMapping("/list-simple")
    public ResponseResult getSimpleList() {
        List<StudyMaterials> list = studyMaterialsService.list();
        return ResponseResult.okResult(list);
    }
}