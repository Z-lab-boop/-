package com.neusoft.nep.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.nep.common.BusinessException;
import com.neusoft.nep.dto.LoginRequest;
import com.neusoft.nep.entity.Admin;
import com.neusoft.nep.mapper.AdminMapper;
import com.neusoft.nep.service.AdminService;
import com.neusoft.nep.vo.LoginVO;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Override
    public LoginVO login(LoginRequest request) {
        Admin admin = getOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getWorkCode, request.getWorkCode())
                .eq(Admin::getPassword, request.getPassword()), false);
        if (admin == null) {
            throw new BusinessException("登录编码或密码错误");
        }
        return new LoginVO(admin.getId(), "admin-" + admin.getId() + "-" + UUID.randomUUID(), admin.getName(), "ADMIN");
    }
}
