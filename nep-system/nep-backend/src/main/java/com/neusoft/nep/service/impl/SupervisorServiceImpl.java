package com.neusoft.nep.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.nep.common.BusinessException;
import com.neusoft.nep.dto.LoginRequest;
import com.neusoft.nep.dto.SupervisorRegisterRequest;
import com.neusoft.nep.entity.Supervisor;
import com.neusoft.nep.mapper.SupervisorMapper;
import com.neusoft.nep.service.SupervisorService;
import com.neusoft.nep.vo.LoginVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SupervisorServiceImpl extends ServiceImpl<SupervisorMapper, Supervisor> implements SupervisorService {

    @Override
    public LoginVO register(SupervisorRegisterRequest request) {
        Long count = lambdaQuery().eq(Supervisor::getPhone, request.getPhone()).count();
        if (count > 0) {
            throw new BusinessException("手机号已注册");
        }
        Supervisor supervisor = new Supervisor();
        supervisor.setPhone(request.getPhone());
        supervisor.setPassword(request.getPassword());
        supervisor.setRealName(request.getRealName());
        supervisor.setAge(request.getAge());
        supervisor.setGender(request.getGender());
        supervisor.setCreateTime(LocalDateTime.now());
        save(supervisor);
        return new LoginVO(supervisor.getId(), token("supervisor", supervisor.getId()), supervisor.getRealName(), "SUPERVISOR");
    }

    @Override
    public LoginVO login(LoginRequest request) {
        Supervisor supervisor = getOne(new LambdaQueryWrapper<Supervisor>()
                .eq(Supervisor::getPhone, request.getPhone())
                .eq(Supervisor::getPassword, request.getPassword()), false);
        if (supervisor == null) {
            throw new BusinessException("手机号或密码错误");
        }
        return new LoginVO(supervisor.getId(), token("supervisor", supervisor.getId()), supervisor.getRealName(), "SUPERVISOR");
    }

    private String token(String role, Long id) {
        return role + "-" + id + "-" + UUID.randomUUID();
    }
}
