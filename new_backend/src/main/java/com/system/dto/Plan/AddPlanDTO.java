package com.system.dto.Plan;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddPlanDTO {
    @NotNull(message = "资料ID不能为空")
    private Long studyMaterialsId;

    private String planName; // 可选，不传则默认为资料标题或"我的计划"
}