package com.neusoft.nep.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.nep.dto.AssignRequest;
import com.neusoft.nep.dto.FeedbackQueryRequest;
import com.neusoft.nep.dto.FeedbackSubmitRequest;
import com.neusoft.nep.entity.Feedback;
import com.neusoft.nep.vo.FeedbackVO;

import java.util.List;

public interface FeedbackService extends IService<Feedback> {
    Feedback submit(FeedbackSubmitRequest request);

    List<FeedbackVO> myFeedback(Long supervisorId);

    IPage<FeedbackVO> pageFeedback(FeedbackQueryRequest request);

    FeedbackVO detail(Long id);

    List<FeedbackVO> workerTasks(Long gridWorkerId);

    void assign(AssignRequest request);
}
