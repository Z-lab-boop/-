package com.neusoft.nep.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.nep.entity.Region;

import java.util.List;

public interface RegionService extends IService<Region> {
    List<String> provinces();

    List<String> cities(String province);
}
