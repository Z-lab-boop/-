package com.neusoft.nep.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.nep.dto.LoginRequest;
import com.neusoft.nep.entity.GridWorker;
import com.neusoft.nep.vo.LoginVO;

import java.util.List;

public interface GridWorkerService extends IService<GridWorker> {
    LoginVO login(LoginRequest request);

    List<GridWorker> availableWorkers(String province, String city);
}
