package com.neusoft.nep.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.nep.entity.Region;
import com.neusoft.nep.mapper.RegionMapper;
import com.neusoft.nep.service.RegionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements RegionService {

    @Override
    public List<String> provinces() {
        return lambdaQuery().orderByAsc(Region::getId).list().stream()
                .map(Region::getProvince)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> cities(String province) {
        return lambdaQuery().eq(Region::getProvince, province)
                .orderByDesc(Region::getIsCapital)
                .orderByAsc(Region::getCity)
                .list()
                .stream()
                .map(Region::getCity)
                .distinct()
                .collect(Collectors.toList());
    }
}
