package com.spm.dto;

import com.spm.common.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RequirementQuery extends PageParam {
    private Long projectId;
    private Integer status;
    private String priority;
    private Long assigneeId;
    private String keyword;
}
