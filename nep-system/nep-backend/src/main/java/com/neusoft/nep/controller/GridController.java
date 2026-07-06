package com.neusoft.nep.controller;

import com.neusoft.nep.common.Result;
import com.neusoft.nep.dto.LoginRequest;
import com.neusoft.nep.service.FeedbackService;
import com.neusoft.nep.service.GridWorkerService;
import com.neusoft.nep.vo.FeedbackVO;
import com.neusoft.nep.vo.LoginVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/grid")
public class GridController {

    private final GridWorkerService gridWorkerService;
    private final FeedbackService feedbackService;

    public GridController(GridWorkerService gridWorkerService, FeedbackService feedbackService) {
        this.gridWorkerService = gridWorkerService;
        this.feedbackService = feedbackService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginRequest request) {
        return Result.success(gridWorkerService.login(request));
    }

    @GetMapping("/tasks")
    public Result<List<FeedbackVO>> tasks(@RequestParam Long gridWorkerId) {
        return Result.success(feedbackService.workerTasks(gridWorkerId));
    }

    @GetMapping("/task/{feedbackId}")
    public Result<FeedbackVO> task(@PathVariable Long feedbackId) {
        return Result.success(feedbackService.detail(feedbackId));
    }
}
