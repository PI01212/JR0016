package com.system.dto.Plan;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateProgressDTO {
    @NotNull(message = "计划ID不能为空")
    private Long planId;

    @NotNull(message = "进度不能为空")
    private Integer progress; // 0-100

    private Integer status;   // 可选，如果进度100自动设为完成
}