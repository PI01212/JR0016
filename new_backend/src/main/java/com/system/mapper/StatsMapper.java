package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.*;
import com.system.vo.DashboardStatsVO;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public interface StatsMapper extends BaseMapper<StudyMaterials> {

    // 1. 获取基础计数
    @Select("SELECT " +
            "(SELECT COUNT(*) FROM study_materials) as totalMaterials, " +
            "(SELECT COUNT(*) FROM study_plan) as totalPlans, " +
            "(SELECT COUNT(*) FROM study_process_log) as totalLogs, " +
            "(SELECT COUNT(*) FROM study_question) as totalQuestions, " +
            "(SELECT COALESCE(SUM(duration_minutes), 0) FROM study_process_log) as totalMinutes, " +
            "(SELECT COALESCE(AVG(feedback_score), 0) FROM study_process_log) as avgScore")
    Map<String, Object> getBaseCounts();

    // 2. 资料状态分布 (用于饼图)
    @Select("SELECT status, COUNT(*) as count FROM study_materials GROUP BY status")
    List<Map<String, Object>> getMaterialsStatusDist();

    // 3. 计划状态分布 (用于饼图)
    @Select("SELECT status, COUNT(*) as count FROM study_plan GROUP BY status")
    List<Map<String, Object>> getPlanStatusDist();

    // 4. 问题状态分布 (用于饼图)
    @Select("SELECT status, COUNT(*) as count FROM study_question GROUP BY status")
    List<Map<String, Object>> getQuestionStatusDist();

    // 5. 近7天学习趋势 (按天统计记录数或时长)
    @Select("SELECT DATE(create_time) as day, COUNT(*) as count " +
            "FROM study_process_log " +
            "WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(create_time) ORDER BY day ASC")
    List<Map<String, Object>> getStudyTrendLast7Days();

    // 6. 评分分布 (1-5分 各有多少条记录)
    @Select("SELECT feedback_score, COUNT(*) as count FROM study_process_log GROUP BY feedback_score ORDER BY feedback_score ASC")
    List<Map<String, Object>> getScoreDistribution();
}