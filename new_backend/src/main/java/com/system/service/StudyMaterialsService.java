package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.StudyMaterial.*;
import com.system.entity.ResponseResult;
import com.system.entity.StudyMaterials;

public interface StudyMaterialsService extends IService<StudyMaterials> {

    ResponseResult getMaterialList(StudyMaterialListDTO listDTO);

    ResponseResult addMaterial(AddStudyMaterialDTO dto, Long userId);

    ResponseResult updateMaterial(UpdateStudyMaterialDTO dto);

    ResponseResult deleteMaterial(Long id);

    ResponseResult getMaterialDetail(Long id);
}