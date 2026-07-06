package com.neusoft.nep.controller;

import com.neusoft.nep.common.Result;
import com.neusoft.nep.dto.AqiSubmitRequest;
import com.neusoft.nep.entity.AqiRecord;
import com.neusoft.nep.service.AqiRecordService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/aqi")
public class AqiController {

    private final AqiRecordService aqiRecordService;

    public AqiController(AqiRecordService aqiRecordService) {
        this.aqiRecordService = aqiRecordService;
    }

    @PostMapping("/submit")
    public Result<AqiRecord> submit(@Valid @RequestBody AqiSubmitRequest request) {
        return Result.success(aqiRecordService.submit(request));
    }
}
