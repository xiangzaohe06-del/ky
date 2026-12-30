package com.ruoyi.system.domain.bo;

import com.ruoyi.common.core.page.PageDomain;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 岗位列表和导出的查询条件。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysPostQuery extends PageDomain {
    private String postCode;
    private String postName;
    private String status;
}
