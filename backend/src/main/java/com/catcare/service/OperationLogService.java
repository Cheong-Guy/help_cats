package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.OperationLog;
import com.catcare.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    public void log(Long userId, String module, String operation, String detail, String ip) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setModule(module);
        log.setOperation(operation);
        log.setDetail(detail);
        log.setIp(ip);
        operationLogMapper.insert(log);
    }

    public IPage<OperationLog> list(String module, int page, int size) {
        Page<OperationLog> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<OperationLog>()
            .orderByDesc(OperationLog::getCreatedAt);
        if (module != null && !module.isBlank()) {
            wrapper.eq(OperationLog::getModule, module.trim());
        }
        return operationLogMapper.selectPage(mpPage, wrapper);
    }
}

