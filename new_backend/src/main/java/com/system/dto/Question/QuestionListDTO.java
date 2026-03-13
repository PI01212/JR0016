package com.system.dto.Question;

import lombok.Data;

@Data
public class QuestionListDTO {
    private Integer pageNum;
    private Integer pageSize;
    private String title; // 标题模糊查询
    // 如果需要按用户筛选（例如管理员查某人的提问），可以加 userId 字段
    private Long userId;
}