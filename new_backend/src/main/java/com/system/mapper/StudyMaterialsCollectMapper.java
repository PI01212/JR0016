package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.StudyMaterialsCollect;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Mapper
public interface StudyMaterialsCollectMapper extends BaseMapper<StudyMaterialsCollect> {

    /**
     * 根据用户ID获取收藏的学习资料ID列表
     */
    List<Long> selectStudyMaterialIdsByUserId(@Param("userId") Long userId);
}