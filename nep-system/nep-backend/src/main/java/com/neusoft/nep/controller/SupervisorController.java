package com.neusoft.nep.controller;

import com.neusoft.nep.common.Result;
import com.neusoft.nep.dto.LoginRequest;
import com.neusoft.nep.dto.SupervisorRegisterRequest;
import com.neusoft.nep.service.SupervisorService;
import com.neusoft.nep.vo.LoginVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Validated
@RestController
@RequestMapping("/supervisor")
public class SupervisorController {

    private final SupervisorService supervisorService;

    public SupervisorController(SupervisorService supervisorService) {
        this.supervisorService = supervisorService;
    }

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody SupervisorRegisterRequest request) {
        return Result.success(supervisorService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginRequest request) {
        return Result.success(supervisorService.login(request));
    }
}
