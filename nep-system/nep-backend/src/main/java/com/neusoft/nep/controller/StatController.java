package com.neusoft.nep.controller;

import com.neusoft.nep.common.Result;
import com.neusoft.nep.service.StatService;
import com.neusoft.nep.vo.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/stat")
public class StatController {

    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping("/province-exceed")
    public Result<List<ProvinceExceedVO>> provinceExceed() {
        return Result.success(statService.provinceExceed());
    }

    @GetMapping("/aqi-distribution")
    public Result<List<AqiDistributionVO>> aqiDistribution() {
        return Result.success(statService.aqiDistribution());
    }

    @GetMapping("/aqi-trend")
    public Result<List<AqiTrendVO>> aqiTrend() {
        return Result.success(statService.aqiTrend());
    }

    @GetMapping("/realtime")
    public Result<RealtimeStatVO> realtime() {
        return Result.success(statService.realtime());
    }

    @GetMapping("/coverage")
    public Result<CoverageVO> coverage() {
        return Result.success(statService.coverage());
    }
}
