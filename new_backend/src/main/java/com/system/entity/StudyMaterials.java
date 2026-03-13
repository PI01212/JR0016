package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("study_materials")
public class StudyMaterials {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String videoUrl;
    private String content;
    private Long createBy;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
