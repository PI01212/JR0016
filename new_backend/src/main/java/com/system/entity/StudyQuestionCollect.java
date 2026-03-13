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
@TableName("study_question_collect")
public class StudyQuestionCollect {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studyQuestionId;
    private Long userId;
    private LocalDateTime createTime;
}