package com.neusoft.nep.service;

import com.neusoft.nep.vo.*;

import java.util.List;

public interface StatService {
    List<ProvinceExceedVO> provinceExceed();

    List<AqiDistributionVO> aqiDistribution();

    List<AqiTrendVO> aqiTrend();

    RealtimeStatVO realtime();

    CoverageVO coverage();
}
