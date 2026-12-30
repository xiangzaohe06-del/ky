package com.ruoyi.system.domain.bo;

import com.ruoyi.common.core.page.PageDomain;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 用户列表和导出的查询条件。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserQuery extends PageDomain {
    private String username;
    private String phone;
    private String status;
    private String deptId;
}
