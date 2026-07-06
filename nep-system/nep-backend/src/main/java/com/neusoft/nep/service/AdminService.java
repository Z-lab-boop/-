package com.neusoft.nep.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.nep.dto.LoginRequest;
import com.neusoft.nep.entity.Admin;
import com.neusoft.nep.vo.LoginVO;

public interface AdminService extends IService<Admin> {
    LoginVO login(LoginRequest request);
}
