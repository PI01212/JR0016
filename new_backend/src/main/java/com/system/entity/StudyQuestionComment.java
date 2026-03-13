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
@TableName("study_question_comment")
public class StudyQuestionComment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studyQuestionId;
    private Long userId; // 回答者ID
    private String comment;
    private LocalDateTime createTime;
}