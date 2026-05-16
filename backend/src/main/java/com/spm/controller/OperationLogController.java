package com.spm.controller;

import com.spm.common.ApiResponse;
import com.spm.common.PageParam;
import com.spm.common.PageResult;
import com.spm.entity.OperationLog;
import com.spm.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operation-logs")
@RequiredArgsConstructor
@Tag(name = "Operation Log", description = "操作日志管理")
public class OperationLogController {

    private final OperationLogService operationLogService;

    @GetMapping
    @PreAuthorize("hasAuthority('system:log:list')")
    @Operation(summary = "分页查询操作日志")
    public ApiResponse<PageResult<OperationLog>> list(PageParam pageParam,
                                                       @RequestParam(required = false) String username,
                                                       @RequestParam(required = false) String module) {
        return ApiResponse.success(
            PageResult.of(operationLogService.listLogs(username, module, pageParam.getPage(), pageParam.getPageSize()))
        );
    }
}
