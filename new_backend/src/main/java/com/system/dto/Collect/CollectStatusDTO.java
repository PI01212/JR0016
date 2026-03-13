package com.system.dto.Collect;

import lombok.Data;

@Data
public class CollectStatusDTO {
    private Long studyMaterialsId;
    private Boolean isCollected; // 是否已收藏
}