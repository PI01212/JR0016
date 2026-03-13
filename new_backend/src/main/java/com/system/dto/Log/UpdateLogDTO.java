package com.system.dto.Log;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateLogDTO {
    @NotNull(message = "记录ID不能为空")
    private Long id;

    private String title;
    private String content;
    private Integer durationMinutes;
    private Integer feedbackScore;
}