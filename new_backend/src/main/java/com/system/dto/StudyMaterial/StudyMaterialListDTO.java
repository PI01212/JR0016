package com.system.dto.StudyMaterial;

import lombok.Data;

@Data
public class StudyMaterialListDTO {
    private Integer pageNum;
    private Integer pageSize;
    private String title; // 标题模糊查询
    private String content; // 内容/描述模糊查询
}