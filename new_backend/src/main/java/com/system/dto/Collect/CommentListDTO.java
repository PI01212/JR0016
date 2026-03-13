package com.system.dto.Collect;

import lombok.Data;

@Data
public class CommentListDTO {
    private Long studyQuestionId; // 必填：查询哪个问题的评论
    private Integer pageNum;
    private Integer pageSize;
}