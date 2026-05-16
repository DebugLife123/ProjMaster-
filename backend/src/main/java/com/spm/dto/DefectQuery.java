package com.spm.dto;

import com.spm.common.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DefectQuery extends PageParam {
    private Long projectId;
    private Integer status;
    private String severity;
    private Long assigneeId;
    private String priority;
    private String keyword;
}
