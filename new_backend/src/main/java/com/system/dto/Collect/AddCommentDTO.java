package com.system.dto.Collect;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddCommentDTO {
    @NotNull(message = "问题ID不能为空")
    private Long studyQuestionId;

    @NotBlank(message = "评论内容不能为空")
    private String comment;
}
