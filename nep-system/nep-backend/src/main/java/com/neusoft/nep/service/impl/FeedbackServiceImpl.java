package com.neusoft.nep.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.nep.common.BusinessException;
import com.neusoft.nep.dto.AssignRequest;
import com.neusoft.nep.dto.FeedbackQueryRequest;
import com.neusoft.nep.dto.FeedbackSubmitRequest;
import com.neusoft.nep.entity.Feedback;
import com.neusoft.nep.entity.GridWorker;
import com.neusoft.nep.entity.Supervisor;
import com.neusoft.nep.mapper.FeedbackMapper;
import com.neusoft.nep.service.FeedbackService;
import com.neusoft.nep.service.GridWorkerService;
import com.neusoft.nep.service.SupervisorService;
import com.neusoft.nep.vo.FeedbackVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {

    private final SupervisorService supervisorService;
    private final GridWorkerService gridWorkerService;

    public FeedbackServiceImpl(SupervisorService supervisorService, GridWorkerService gridWorkerService) {
        this.supervisorService = supervisorService;
        this.gridWorkerService = gridWorkerService;
    }

    @Override
    public Feedback submit(FeedbackSubmitRequest request) {
        Supervisor supervisor = supervisorService.getById(request.getSupervisorId());
        if (supervisor == null) {
            throw new BusinessException("监督员不存在");
        }
        Feedback feedback = new Feedback();
        feedback.setSupervisorId(request.getSupervisorId());
        feedback.setProvince(request.getProvince());
        feedback.setCity(request.getCity());
        feedback.setDetailAddress(request.getDetailAddress());
        feedback.setEstimateAqiLevel(request.getEstimateAqiLevel());
        feedback.setAirDesc(request.getAirDesc());
        feedback.setStatus(0);
        feedback.setCreateTime(LocalDateTime.now());
        save(feedback);
        return feedback;
    }

    @Override
    public List<FeedbackVO> myFeedback(Long supervisorId) {
        return baseMapper.selectMyFeedback(supervisorId);
    }

    @Override
    public IPage<FeedbackVO> pageFeedback(FeedbackQueryRequest request) {
        Page<FeedbackVO> page = new Page<>(request.getCurrent(), request.getSize());
        return baseMapper.selectFeedbackPage(page, request.getProvince(), request.getCity(), request.getStatus());
    }

    @Override
    public FeedbackVO detail(Long id) {
        FeedbackVO detail = baseMapper.selectFeedbackDetail(id);
        if (detail == null) {
            throw new BusinessException("反馈不存在");
        }
        return detail;
    }

    @Override
    public List<FeedbackVO> workerTasks(Long gridWorkerId) {
        return baseMapper.selectWorkerTasks(gridWorkerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assign(AssignRequest request) {
        Feedback feedback = getById(request.getFeedbackId());
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }
        if (Integer.valueOf(2).equals(feedback.getStatus())) {
            throw new BusinessException("已完成反馈不能重新指派");
        }
        GridWorker worker = gridWorkerService.getById(request.getGridWorkerId());
        if (worker == null || !Integer.valueOf(1).equals(worker.getWorkStatus())) {
            throw new BusinessException("网格员不存在或不可工作");
        }
        feedback.setGridWorkerId(request.getGridWorkerId());
        feedback.setStatus(1);
        feedback.setAssignTime(LocalDateTime.now());
        updateById(feedback);
    }
}
