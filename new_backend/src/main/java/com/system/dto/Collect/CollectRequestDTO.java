package com.system.dto.Collect;

import lombok.Data;

@Data
public class CollectRequestDTO {
    private Long studyMaterialsId; // 资料ID
    // userId 通常从 Token 中获取，不需要前端传
}