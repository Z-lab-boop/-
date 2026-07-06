package com.neusoft.nep.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.nep.common.BusinessException;
import com.neusoft.nep.dto.LoginRequest;
import com.neusoft.nep.entity.GridWorker;
import com.neusoft.nep.mapper.GridWorkerMapper;
import com.neusoft.nep.service.GridWorkerService;
import com.neusoft.nep.vo.LoginVO;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GridWorkerServiceImpl extends ServiceImpl<GridWorkerMapper, GridWorker> implements GridWorkerService {

    @Override
    public LoginVO login(LoginRequest request) {
        GridWorker worker = getOne(new LambdaQueryWrapper<GridWorker>()
                .eq(GridWorker::getWorkCode, request.getWorkCode())
                .eq(GridWorker::getPassword, request.getPassword()), false);
        if (worker == null) {
            throw new BusinessException("登录编码或密码错误");
        }
        if (!Integer.valueOf(1).equals(worker.getWorkStatus())) {
            throw new BusinessException("该网格员账号已停用");
        }
        return new LoginVO(worker.getId(), "grid-" + worker.getId() + "-" + UUID.randomUUID(), worker.getName(), "GRID");
    }

    @Override
    public List<GridWorker> availableWorkers(String province, String city) {
        List<GridWorker> workers = lambdaQuery().eq(GridWorker::getWorkStatus, 1).list();
        List<GridWorker> local = workers.stream()
                .filter(worker -> worker.getProvince().equals(province) && worker.getCity().equals(city))
                .collect(Collectors.toList());
        if (!local.isEmpty()) {
            return local;
        }
        return workers.stream()
                .sorted(Comparator.comparing((GridWorker worker) -> !worker.getProvince().equals(province))
                        .thenComparing(GridWorker::getId))
                .collect(Collectors.toList());
    }
}
