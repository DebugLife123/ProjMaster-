package com.spm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.OperationLog;

public interface OperationLogService {

    IPage<OperationLog> listLogs(String username, String module, long page, long pageSize);

    void saveLog(OperationLog log);
}
