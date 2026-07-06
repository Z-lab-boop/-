package com.neusoft.nep.controller;

import com.neusoft.nep.common.Result;
import com.neusoft.nep.service.RegionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/region")
public class RegionController {

    private final RegionService regionService;

    public RegionController(RegionService regionService) {
        this.regionService = regionService;
    }

    @GetMapping("/provinces")
    public Result<List<String>> provinces() {
        return Result.success(regionService.provinces());
    }

    @GetMapping("/cities")
    public Result<List<String>> cities(@RequestParam String province) {
        return Result.success(regionService.cities(province));
    }
}
