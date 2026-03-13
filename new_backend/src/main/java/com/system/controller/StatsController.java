package com.system.controller;

import com.system.entity.ResponseResult;
import com.system.service.StatsService;
import com.system.vo.DashboardStatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/dashboard")
    public ResponseResult getDashboardData() {
        DashboardStatsVO vo = statsService.getDashboardStats();
        return ResponseResult.okResult(vo);
    }
}