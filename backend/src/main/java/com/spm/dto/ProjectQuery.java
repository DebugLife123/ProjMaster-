package com.spm.dto;

import com.spm.common.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ProjectQuery extends PageParam {
    private Integer status;
    private String type;
    private String keyword;
}
