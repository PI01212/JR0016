package com.system.dto.Log;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddLogDTO {

    @NotBlank(message = "记录标题不能为空")
    private String title;

    @NotBlank(message = "学习内容不能为空")
    private String content;

    @Min(value = 0, message = "耗时不能为负数")
    private Integer durationMinutes;

    @Min(value = 1, message = "评分最低1分")
    @Max(value = 5, message = "评分最高5分")
    private Integer feedbackScore;
}
