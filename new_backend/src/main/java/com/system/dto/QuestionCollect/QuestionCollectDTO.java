package com.system.dto.QuestionCollect;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuestionCollectDTO {
    @NotNull(message = "问题ID不能为空")
    private Long studyQuestionId;
}