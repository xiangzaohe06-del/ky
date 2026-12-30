package com.ruoyi.system.domain.bo;

import com.ruoyi.common.core.page.PageDomain;
import lombok.Data;

/**
 * 角色列表查询参数 BO
 *
 * <p>对应前端 GET /system/role/list 的查询参数，避免在 Controller 中堆叠大量 @RequestParam。</p>
 *
 * @author ruoyi
 */
@Data
public class SysRoleQuery extends PageDomain {

    /** 角色名（模糊查询） */
    private String roleName;

    /** 角色编码（模糊查询） */
    private String roleKey;

    /** 状态（0 启用 1 停用） */
    private String status;
}