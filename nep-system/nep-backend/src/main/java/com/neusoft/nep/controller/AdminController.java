package com.neusoft.nep.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.neusoft.nep.common.Result;
import com.neusoft.nep.dto.*;
import com.neusoft.nep.entity.GridWorker;
import com.neusoft.nep.service.*;
import com.neusoft.nep.vo.AqiRecordVO;
import com.neusoft.nep.vo.FeedbackVO;
import com.neusoft.nep.vo.LoginVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final FeedbackService feedbackService;
    private final GridWorkerService gridWorkerService;
    private final AqiRecordService aqiRecordService;

    public AdminController(AdminService adminService, FeedbackService feedbackService, GridWorkerService gridWorkerService, AqiRecordService aqiRecordService) {
        this.adminService = adminService;
        this.feedbackService = feedbackService;
        this.gridWorkerService = gridWorkerService;
        this.aqiRecordService = aqiRecordService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginRequest request) {
        return Result.success(adminService.login(request));
    }

    @GetMapping("/feedback/list")
    public Result<IPage<FeedbackVO>> feedbackList(FeedbackQueryRequest request) {
        return Result.success(feedbackService.pageFeedback(request));
    }

    @GetMapping("/feedback/{id}")
    public Result<FeedbackVO> feedbackDetail(@PathVariable Long id) {
        return Result.success(feedbackService.detail(id));
    }

    @GetMapping("/grid/available")
    public Result<List<GridWorker>> availableWorkers(@RequestParam String province, @RequestParam String city) {
        return Result.success(gridWorkerService.availableWorkers(province, city));
    }

    @PostMapping("/feedback/assign")
    public Result<Void> assign(@Valid @RequestBody AssignRequest request) {
        feedbackService.assign(request);
        return Result.success();
    }

    @GetMapping("/aqi/list")
    public Result<IPage<AqiRecordVO>> aqiList(AqiQueryRequest request) {
        return Result.success(aqiRecordService.pageAqi(request));
    }

    @GetMapping("/aqi/{id}")
    public Result<AqiRecordVO> aqiDetail(@PathVariable Long id) {
        return Result.success(aqiRecordService.detail(id));
    }
}
