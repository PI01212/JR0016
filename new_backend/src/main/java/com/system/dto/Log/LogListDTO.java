package com.system.dto.Log;

import lombok.Data;

@Data
public class LogListDTO {
    private Long userId;       // 用于管理员查询特定学生，普通用户忽略
    private Long materialId;   // 筛选特定资料的记录
    private Integer pageNum;
    private Integer pageSize;
}