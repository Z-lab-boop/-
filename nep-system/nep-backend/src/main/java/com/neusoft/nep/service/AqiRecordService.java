package com.neusoft.nep.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.nep.dto.AqiQueryRequest;
import com.neusoft.nep.dto.AqiSubmitRequest;
import com.neusoft.nep.entity.AqiRecord;
import com.neusoft.nep.vo.AqiRecordVO;

public interface AqiRecordService extends IService<AqiRecord> {
    AqiRecord submit(AqiSubmitRequest request);

    IPage<AqiRecordVO> pageAqi(AqiQueryRequest request);

    AqiRecordVO detail(Long id);
}
