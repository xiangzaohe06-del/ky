package com.ruoyi.common.core.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * 部门表 sys_dept
 * 
 * @author ruoyi
 */
/**
 * casbin 规则对象 casbin_rule
 */
public class CasbinRule extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 策略类型，通常为 p */
    private String ptype;

    /** 角色标识 roleKey */
    private String v0;

    /** 资源路径 path */
    private String v1;

    /** 请求方法 method */
    private String v2;

    /** 扩展字段 */
    private String v3;

    /** 扩展字段 */
    private String v4;

    /** 扩展字段 */
    private String v5;

    /** 主键ID */
    private Integer id;

    public String getPtype() { return ptype; }
    public void setPtype(String ptype) { this.ptype = ptype; }

    public String getV0() { return v0; }
    public void setV0(String v0) { this.v0 = v0; }

    public String getV1() { return v1; }
    public void setV1(String v1) { this.v1 = v1; }

    public String getV2() { return v2; }
    public void setV2(String v2) { this.v2 = v2; }

    public String getV3() { return v3; }
    public void setV3(String v3) { this.v3 = v3; }

    public String getV4() { return v4; }
    public void setV4(String v4) { this.v4 = v4; }

    public String getV5() { return v5; }
    public void setV5(String v5) { this.v5 = v5; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
}
