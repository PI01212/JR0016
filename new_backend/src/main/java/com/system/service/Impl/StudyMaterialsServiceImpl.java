package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.StudyMaterial.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyMaterials;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StudyMaterialsMapper;
import com.system.service.StudyMaterialsService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import com.system.vo.StudyMaterialVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service("studyMaterialsService")
public class StudyMaterialsServiceImpl extends ServiceImpl<StudyMaterialsMapper, StudyMaterials> implements StudyMaterialsService {

    @Autowired
    private StudyMaterialsMapper studyMaterialsMapper;

    @Override
    public ResponseResult getMaterialList(StudyMaterialListDTO listDTO) {
        Integer currentPage = listDTO.getPageNum() != null ? listDTO.getPageNum() : 1;
        Integer pageSize = listDTO.getPageSize() != null ? listDTO.getPageSize() : 10;

        Page<StudyMaterials> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<StudyMaterials> queryWrapper = new LambdaQueryWrapper<>();

        // 1. 标题模糊查询
        if (StringUtils.hasText(listDTO.getTitle())) {
            queryWrapper.like(StudyMaterials::getTitle, listDTO.getTitle().trim());
        }

        // 2. 内容/描述模糊查询
        if (StringUtils.hasText(listDTO.getContent())) {
            queryWrapper.like(StudyMaterials::getContent, listDTO.getContent().trim());
        }

        // 3. 默认只查询状态正常的资料 (可选，根据业务需求决定)
        // queryWrapper.eq(StudyMaterials::getStatus, 1);

        // 4. 按创建时间倒序排列
        queryWrapper.orderByDesc(StudyMaterials::getCreateTime);

        // 执行分页
        page(page, queryWrapper);

        List<StudyMaterials> records = page.getRecords();

        // 如果有专门的 VO 类，在这里进行 copyBeanList 转换
        List<StudyMaterialVo> voList = BeanCopyUtils.copyBeanList(records, StudyMaterialVo.class);
        // 这里暂时直接用实体列表返回，或者你需要创建对应的 VO 类
        PageVo pageVo = new PageVo(voList, page.getTotal());

        return ResponseResult.okResult(pageVo);
    }

    @Override
    @Transactional
    public ResponseResult addMaterial(AddStudyMaterialDTO dto, Long userId) {
        StudyMaterials material = BeanCopyUtils.copyBean(dto, StudyMaterials.class);
        material.setCreateBy(userId);
        material.setCreateTime(LocalDateTime.now());
        material.setUpdateTime(LocalDateTime.now());

        // 如果状态为空，默认设为发布(1)或草稿(0)，视业务而定
        if (material.getStatus() == null) {
            material.setStatus(1);
        }

        boolean saveSuccess = save(material);
        if (saveSuccess) {
            return ResponseResult.okResult();
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional
    public ResponseResult updateMaterial(UpdateStudyMaterialDTO dto) {
        if (dto.getId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }

        StudyMaterials material = BeanCopyUtils.copyBean(dto, StudyMaterials.class);
        material.setUpdateTime(LocalDateTime.now());
        // 更新时不修改 createBy 和 createTime

        boolean updateSuccess = updateById(material);
        if (updateSuccess) {
            return ResponseResult.okResult();
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional
    public ResponseResult deleteMaterial(Long id) {
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }
        boolean removeSuccess = removeById(id);
        if (removeSuccess) {
            return ResponseResult.okResult();
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResponseResult getMaterialDetail(Long id) {
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND);
        }
        StudyMaterials material = getById(id);
        if (material == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        return ResponseResult.okResult(material);
    }
}