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
@TableName("study_process_log")
public class StudyProcessLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;            // 学生ID
    private String title;           // 记录标题
    private String content;         // 详细内容/反馈
    private Integer durationMinutes;// 学习耗时(分钟)
    private Integer feedbackScore;  // 自我评分 1-5
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}