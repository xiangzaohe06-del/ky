package com.ruoyi.system.domain.bo;

import com.ruoyi.common.core.domain.entity.SysRole;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/** 角色新增、修改参数，菜单和 API 权限由服务层分别保存。 */
@Data
@AutoMapper(target = SysRole.class)
public class RoleAddUpdate {
    private Long roleId;
    @NotBlank
    @Size(max = 30)
    private String roleName;
    @NotBlank
    @Size(max = 100)
    private String roleKey;
    @NotNull
    private Integer roleSort;
    private String status;
    private String dataScope;
    private String remark;
    private String createBy;
    private String updateBy;
    private List<Long> menuIds;
    @Valid
    private List<RoleApiBo> apiIds;
}
