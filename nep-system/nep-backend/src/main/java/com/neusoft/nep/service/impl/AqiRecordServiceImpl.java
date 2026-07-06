package com.neusoft.nep.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.nep.common.BusinessException;
import com.neusoft.nep.dto.AqiQueryRequest;
import com.neusoft.nep.dto.AqiSubmitRequest;
import com.neusoft.nep.entity.AqiRecord;
import com.neusoft.nep.entity.Feedback;
import com.neusoft.nep.entity.GridWorker;
import com.neusoft.nep.mapper.AqiRecordMapper;
import com.neusoft.nep.service.AqiRecordService;
import com.neusoft.nep.service.FeedbackService;
import com.neusoft.nep.service.GridWorkerService;
import com.neusoft.nep.vo.AqiRecordVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AqiRecordServiceImpl extends ServiceImpl<AqiRecordMapper, AqiRecord> implements AqiRecordService {

    private final FeedbackService feedbackService;
    private final GridWorkerService gridWorkerService;

    public AqiRecordServiceImpl(FeedbackService feedbackService, GridWorkerService gridWorkerService) {
        this.feedbackService = feedbackService;
        this.gridWorkerService = gridWorkerService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AqiRecord submit(AqiSubmitRequest request) {
        Feedback feedback = feedbackService.getById(request.getFeedbackId());
        if (feedback == null) {
            throw new BusinessException("反馈任务不存在");
        }
        if (!Integer.valueOf(1).equals(feedback.getStatus())) {
            throw new BusinessException("反馈任务未指派或已完成");
        }
        if (!request.getGridWorkerId().equals(feedback.getGridWorkerId())) {
            throw new BusinessException("该任务未指派给当前网格员");
        }
        GridWorker worker = gridWorkerService.getById(request.getGridWorkerId());
        if (worker == null || !Integer.valueOf(1).equals(worker.getWorkStatus())) {
            throw new BusinessException("网格员不存在或不可工作");
        }
        int aqiLevel = Math.max(request.getSo2Level(), Math.max(request.getCoLevel(), request.getPm25Level()));
        AqiRecord record = new AqiRecord();
        record.setFeedbackId(request.getFeedbackId());
        record.setGridWorkerId(request.getGridWorkerId());
        record.setProvince(feedback.getProvince());
        record.setCity(feedback.getCity());
        record.setSo2Level(request.getSo2Level());
        record.setCoLevel(request.getCoLevel());
        record.setPm25Level(request.getPm25Level());
        record.setAqiLevel(aqiLevel);
        record.setIsExceed(aqiLevel > 1);
        record.setCreateTime(LocalDateTime.now());
        save(record);

        feedback.setStatus(2);
        feedbackService.updateById(feedback);
        return record;
    }

    @Override
    public IPage<AqiRecordVO> pageAqi(AqiQueryRequest request) {
        Page<AqiRecordVO> page = new Page<>(request.getCurrent(), request.getSize());
        return baseMapper.selectAqiPage(page, request.getProvince(), request.getCity(), request.getIsExceed());
    }

    @Override
    public AqiRecordVO detail(Long id) {
        AqiRecordVO detail = baseMapper.selectAqiDetail(id);
        if (detail == null) {
            throw new BusinessException("实测AQI记录不存在");
        }
        return detail;
    }
}
