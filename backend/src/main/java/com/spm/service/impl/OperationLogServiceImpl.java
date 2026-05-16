package com.spm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spm.entity.OperationLog;
import com.spm.mapper.OperationLogMapper;
import com.spm.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public IPage<OperationLog> listLogs(String username, String module, long page, long pageSize) {
        Page<OperationLog> pageParam = new Page<>(page, pageSize);
        return operationLogMapper.selectPageWithFilter(pageParam, username, module, null, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveLog(OperationLog log) {
        operationLogMapper.insert(log);
    }
}
