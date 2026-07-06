package com.neusoft.nep.service.impl;

import com.neusoft.nep.mapper.AqiRecordMapper;
import com.neusoft.nep.mapper.StatMapper;
import com.neusoft.nep.service.StatService;
import com.neusoft.nep.vo.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class StatServiceImpl implements StatService {

    private final AqiRecordMapper aqiRecordMapper;
    private final StatMapper statMapper;

    public StatServiceImpl(AqiRecordMapper aqiRecordMapper, StatMapper statMapper) {
        this.aqiRecordMapper = aqiRecordMapper;
        this.statMapper = statMapper;
    }

    @Override
    public List<ProvinceExceedVO> provinceExceed() {
        return aqiRecordMapper.selectProvinceExceed();
    }

    @Override
    public List<AqiDistributionVO> aqiDistribution() {
        return aqiRecordMapper.selectAqiDistribution();
    }

    @Override
    public List<AqiTrendVO> aqiTrend() {
        return aqiRecordMapper.selectAqiTrend();
    }

    @Override
    public RealtimeStatVO realtime() {
        return new RealtimeStatVO(statMapper.totalAqiCount(), statMapper.goodAqiCount(), statMapper.exceedAqiCount());
    }

    @Override
    public CoverageVO coverage() {
        Long totalProvince = statMapper.totalProvinceCount();
        Long usedProvince = statMapper.usedProvinceCount();
        Long totalCity = statMapper.totalCityCount();
        Long usedCity = statMapper.usedCityCount();
        return new CoverageVO(usedProvince, totalProvince, rate(usedProvince, totalProvince), usedCity, totalCity, rate(usedCity, totalCity));
    }

    private BigDecimal rate(Long used, Long total) {
        if (total == null || total == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(used == null ? 0 : used)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}
