package com.ruoyi.system.domain.bo;

import lombok.Data;

/** 角色关联的 API 权限，对应 casbin_rule 的路径和请求方法。 */
@Data
public class RoleApiBo {
    private String path;
    private String method;
}
