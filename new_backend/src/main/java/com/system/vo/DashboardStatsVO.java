package com.system.vo;

import lombok.Data;

@Data
public class DashboardStatsVO {
    // 概览数字
    private Long totalMaterials;
    private Long totalPlans;
    private Long totalLogs;
    private Long totalQuestions;
    private Integer totalStudyMinutes; // 总学习时长(分钟)
    private Double avgFeedbackScore;   // 平均评分

    // ECharts 数据源
    private ChartData materialsStatusChart;   // 资料状态饼图
    private ChartData planStatusChart;        // 计划状态饼图
    private ChartData questionStatusChart;    // 问题状态饼图
    private ChartData studyTrendChart;        // 学习趋势柱状图 (近7天)
    private ChartData scoreDistributionChart; // 评分分布柱状图
}
