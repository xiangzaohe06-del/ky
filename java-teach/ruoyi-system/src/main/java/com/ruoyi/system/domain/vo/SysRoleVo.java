package com.ruoyi.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.ruoyi.common.core.domain.entity.SysRole;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/** 角色列表和详情返回对象。 */
@Data
public class SysRoleVo {
    private Long roleId;
    private String roleName;
    private String roleKey;
    private Integer roleSort;
    private String dataScope;
    private String status;
    private String flag;
    private String createBy;
    private String updateBy;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Date deleteTime;
    private Long[] menuIds;
    private Long[] deptIds;

    public static SysRoleVo from(SysRole role) {
        if (role == null) return null;
        SysRoleVo vo = new SysRoleVo();
        BeanUtils.copyProperties(role, vo);
        return vo;
    }

    public static List<SysRoleVo> fromList(List<SysRole> roles) {
        return roles == null ? Collections.emptyList()
                : roles.stream().map(SysRoleVo::from).collect(Collectors.toList());
    }
}
