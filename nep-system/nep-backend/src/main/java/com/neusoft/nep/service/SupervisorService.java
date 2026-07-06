package com.neusoft.nep.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.nep.dto.LoginRequest;
import com.neusoft.nep.dto.SupervisorRegisterRequest;
import com.neusoft.nep.entity.Supervisor;
import com.neusoft.nep.vo.LoginVO;

public interface SupervisorService extends IService<Supervisor> {
    LoginVO register(SupervisorRegisterRequest request);

    LoginVO login(LoginRequest request);
}
