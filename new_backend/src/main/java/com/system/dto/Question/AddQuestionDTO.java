package com.system.dto.Question;

import lombok.Data;

@Data
public class AddQuestionDTO {
    private String title;
    private String content;
    // 不需要传 status，后端默认设为 0
}