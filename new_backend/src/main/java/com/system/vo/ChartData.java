package com.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChartData {
    private List<String> categories; // X轴或图例名称
    private List<Integer> values;    // 数值
    private String title;            // 图表标题
}
