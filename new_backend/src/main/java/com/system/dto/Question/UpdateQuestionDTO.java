package com.system.dto.Question;

import lombok.Data;

@Data
public class UpdateQuestionDTO {
    private Long id;
    private String title;
    private String content;
    // 普通用户修改通常不改状态，管理员审核时才改状态，这里暂只开放内容修改
}