package com.system.dto.StudyMaterial;

import lombok.Data;

@Data
public class UpdateStudyMaterialDTO {
    private Long id;
    private String title;
    private String videoUrl;
    private String content;
    private Integer status;
}