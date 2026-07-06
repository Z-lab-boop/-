package com.neusoft.nep.controller;

import com.neusoft.nep.common.Result;
import com.neusoft.nep.dto.FeedbackSubmitRequest;
import com.neusoft.nep.entity.Feedback;
import com.neusoft.nep.service.FeedbackService;
import com.neusoft.nep.vo.FeedbackVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public Result<Feedback> submit(@Valid @RequestBody FeedbackSubmitRequest request) {
        return Result.success(feedbackService.submit(request));
    }

    @GetMapping("/my")
    public Result<List<FeedbackVO>> my(@RequestParam Long supervisorId) {
        return Result.success(feedbackService.myFeedback(supervisorId));
    }
}
