package com.system.dto.StudyMaterial;

import lombok.Data;

@Data
public class AddStudyMaterialDTO {
    private String title;
    private String videoUrl;
    private String content;
    private Integer status; // 1:发布, 0:草稿
}
