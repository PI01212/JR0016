package com.system.service.Impl;

import com.system.vo.ChartData;
import com.system.mapper.StatsMapper;

import com.system.service.StatsService;
import com.system.vo.DashboardStatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private StatsMapper statsMapper;

    @Override
    public DashboardStatsVO getDashboardStats() {
        DashboardStatsVO vo = new DashboardStatsVO();

        // 1. 填充基础数字
        Map<String, Object> counts = statsMapper.getBaseCounts();
        vo.setTotalMaterials(getLong(counts, "totalMaterials"));
        vo.setTotalPlans(getLong(counts, "totalPlans"));
        vo.setTotalLogs(getLong(counts, "totalLogs"));
        vo.setTotalQuestions(getLong(counts, "totalQuestions"));
        vo.setTotalStudyMinutes(getInt(counts, "totalMinutes"));
        vo.setAvgFeedbackScore(getDouble(counts, "avgScore"));

        // 2. 资料状态饼图 (0-下架, 1-上架, 2-其他)
        vo.setMaterialsStatusChart(buildChartData(
                statsMapper.getMaterialsStatusDist(),
                "资料状态分布",
                s -> {
                    if ("1".equals(s)) return "已上架";
                    if ("0".equals(s)) return "待审核/下架";
                    return "其他";
                }
        ));

        // 3. 计划状态饼图 (0-学习中, 1-已完成, 2-已放弃)
        vo.setPlanStatusChart(buildChartData(
                statsMapper.getPlanStatusDist(),
                "计划状态分布",
                s -> {
                    if ("0".equals(s)) return "学习中";
                    if ("1".equals(s)) return "已完成";
                    if ("2".equals(s)) return "已放弃";
                    return "未知";
                }
        ));

        // 4. 问题状态饼图
        vo.setQuestionStatusChart(buildChartData(
                statsMapper.getQuestionStatusDist(),
                "问题状态分布",
                s -> {
                    if ("0".equals(s)) return "待审核";
                    if ("1".equals(s)) return "已上架";
                    if ("2".equals(s)) return "已下架";
                    return "其他";
                }
        ));

        // 5. 学习趋势柱状图 (近7天)
        vo.setStudyTrendChart(buildChartData(
                statsMapper.getStudyTrendLast7Days(),
                "近7天学习记录趋势",
                s -> s, // 日期字符串直接作为类别
                true   // 标记为时间序列，可能需要特殊处理日期格式化，这里简化
        ));

        // 6. 评分分布柱状图
        vo.setScoreDistributionChart(buildChartData(
                statsMapper.getScoreDistribution(),
                "用户评分分布",
                s -> s + "星"
        ));

        return vo;
    }

    // 辅助方法：将 List<Map> 转为 ChartData
    private ChartData buildChartData(List<Map<String, Object>> data, String title, java.util.function.Function<String, String> nameMapper) {
        return buildChartData(data, title, nameMapper, false);
    }

    private ChartData buildChartData(List<Map<String, Object>> data, String title, java.util.function.Function<String, String> nameMapper, boolean isDate) {
        List<String> categories = new ArrayList<>();
        List<Integer> values = new ArrayList<>();

        for (Map<String, Object> row : data) {
            String key = row.keySet().iterator().next(); // 假设第一列是分组键 (status/day/score)
            // 注意：MyBatis 返回的 Map 键可能是 "status", "day", "feedback_score" 等，需要根据具体 SQL 调整取值逻辑
            // 这里为了通用性，假设 key 是分组字段名，value 是 count
            // 实际开发中建议明确指定 key，例如 row.get("status")

            // 修正：根据 SQL，分组列名不同，这里做动态处理
            String groupKey = "";
            Number countVal = null;

            if (row.containsKey("status")) {
                groupKey = row.get("status").toString();
                countVal = (Number) row.get("count");
            } else if (row.containsKey("day")) {
                groupKey = row.get("day").toString();
                countVal = (Number) row.get("count");
            } else if (row.containsKey("feedback_score")) {
                groupKey = row.get("feedback_score").toString();
                countVal = (Number) row.get("count");
            }

            if (groupKey != null && countVal != null) {
                categories.add(nameMapper.apply(groupKey));
                values.add(countVal.intValue());
            }
        }
        return new ChartData(categories, values, title);
    }

    private Long getLong(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val instanceof Number ? ((Number) val).longValue() : 0L;
    }

    private Integer getInt(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val instanceof Number ? ((Number) val).intValue() : 0;
    }

    private Double getDouble(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val instanceof Number ? ((Number) val).doubleValue() : 0.0;
    }
}