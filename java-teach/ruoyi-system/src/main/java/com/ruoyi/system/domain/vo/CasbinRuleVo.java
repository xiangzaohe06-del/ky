package com.ruoyi.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;
/**
 * 策略路径 VO
 */
public class CasbinRuleVo
{
    private String ptype;
    private String roleKey;
    private String path;
    private String method;
    private Integer id;

    public String getPtype() { return ptype; }
    public void setPtype(String ptype) { this.ptype = ptype; }

    public String getRoleKey() { return roleKey; }
    public void setRoleKey(String roleKey) { this.roleKey = roleKey; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
}
