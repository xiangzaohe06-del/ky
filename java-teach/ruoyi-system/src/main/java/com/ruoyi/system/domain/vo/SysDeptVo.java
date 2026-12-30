package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.annotation.Excel;

/**
 * 部门树返回对象 sys_depts
 *
 * <p>字段与 sys_depts 表列一一对应，仅用于接口返回（/system/dept/deptTree），不参与框架登录/权限逻辑。
 * 注意：该表的部门路径列名为 dept_path、排序列名为 sort、软删除列名为 delete_time（为 null 时不返回）。
 * 同时承载导出功能（@Excel 注解），由 findForExport 返回后交由 ExcelUtil 写入临时文件。</p>
 *
 * @author ruoyi
 */
public class SysDeptVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 部门ID */
    @JsonProperty("deptId")
    @Excel(name = "部门ID")
    private Long deptId;

    /** 上级部门ID */
    @JsonProperty("parentId")
    @Excel(name = "上级部门ID")
    private Long parentId;

    /** 部门路径 */
    @JsonProperty("deptPath")
    @Excel(name = "部门路径")
    private String deptPath;

    /** 部门名称 */
    @JsonProperty("deptName")
    @Excel(name = "部门名称")
    private String deptName;

    /** 排序 */
    @JsonProperty("sort")
    @Excel(name = "排序")
    private Integer sort;

    /** 负责人 */
    @JsonProperty("leader")
    @Excel(name = "负责人")
    private String leader;

    /** 手机 */
    @JsonProperty("phone")
    @Excel(name = "联系电话")
    private String phone;

    /** 邮箱 */
    @JsonProperty("email")
    @Excel(name = "邮箱")
    private String email;

    /** 状态（0正常 1停用） */
    @JsonProperty("status")
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 创建人 */
    @JsonProperty("createBy")
    private String createBy;

    /** 修改人 */
    @JsonProperty("updateBy")
    private String updateBy;

    /** 创建时间 */
    @JsonProperty("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 修改时间 */
    @JsonProperty("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 删除时间（软删除，为 null 时不返回给前端） */
    @JsonProperty("delete_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Date deleteTime;

    /** 子部门 */
    @JsonProperty("children")
    private List<SysDeptVo> children = new ArrayList<SysDeptVo>();

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }

    public Long getParentId()
    {
        return parentId;
    }

    public void setParentId(Long parentId)
    {
        this.parentId = parentId;
    }

    public String getDeptPath()
    {
        return deptPath;
    }

    public void setDeptPath(String deptPath)
    {
        this.deptPath = deptPath;
    }

    public String getDeptName()
    {
        return deptName;
    }

    public void setDeptName(String deptName)
    {
        this.deptName = deptName;
    }

    public Integer getSort()
    {
        return sort;
    }

    public void setSort(Integer sort)
    {
        this.sort = sort;
    }

    public String getLeader()
    {
        return leader;
    }

    public void setLeader(String leader)
    {
        this.leader = leader;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getCreateBy()
    {
        return createBy;
    }

    public void setCreateBy(String createBy)
    {
        this.createBy = createBy;
    }

    public String getUpdateBy()
    {
        return updateBy;
    }

    public void setUpdateBy(String updateBy)
    {
        this.updateBy = updateBy;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    public Date getDeleteTime()
    {
        return deleteTime;
    }

    public void setDeleteTime(Date deleteTime)
    {
        this.deleteTime = deleteTime;
    }

    public List<SysDeptVo> getChildren()
    {
        return children;
    }

    public void setChildren(List<SysDeptVo> children)
    {
        this.children = children;
    }
}
