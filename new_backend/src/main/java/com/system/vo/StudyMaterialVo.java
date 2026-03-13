package com.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StudyMaterialVo {
    private Long id;
    private String title;
    private String videoUrl;
    private String content;
    private Long createBy;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
