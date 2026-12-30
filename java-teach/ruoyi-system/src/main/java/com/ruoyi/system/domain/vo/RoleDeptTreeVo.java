package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 角色部门树返回对象
 *
 * <p>用于角色分配部门时，返回该角色已选中的部门 ID 列表与完整部门树。</p>
 *
 * @author ruoyi
 */
public class RoleDeptTreeVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 该角色已选中的部门 ID 列表（checkedKeys） */
    private List<Long> checkedKeys;

    /** 部门树（全部部门） */
    private List<SysDeptVo> depts;

    public RoleDeptTreeVo()
    {
    }

    public RoleDeptTreeVo(List<Long> checkedKeys, List<SysDeptVo> depts)
    {
        this.checkedKeys = checkedKeys;
        this.depts = depts;
    }

    public List<Long> getCheckedKeys()
    {
        return checkedKeys;
    }

    public void setCheckedKeys(List<Long> checkedKeys)
    {
        this.checkedKeys = checkedKeys;
    }

    public List<SysDeptVo> getDepts()
    {
        return depts;
    }

    public void setDepts(List<SysDeptVo> depts)
    {
        this.depts = depts;
    }

    @Override
    public String toString()
    {
        return "RoleDeptTreeVo{" +
                "checkedKeys=" + checkedKeys +
                ", depts=" + depts +
                '}';
    }
}