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
@TableName("study_plan")
public class StudyPlan {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;            // 用户ID
    private Long studyMaterialsId;  // 关联的学习资料ID
    private String planName;        // 可选：用户给这个计划起的名字
    private Integer status;         // 0-学习中，1-已完成，2-已放弃
    private Integer progress;       // 进度 0-100
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}