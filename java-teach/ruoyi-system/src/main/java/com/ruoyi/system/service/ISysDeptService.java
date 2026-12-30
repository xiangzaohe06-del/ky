package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.system.domain.bo.SysDeptQuery;
import com.ruoyi.system.domain.vo.SysDeptVo;

/**
 * 部门管理 服务层
 *
 * @author ruoyi
 */
public interface ISysDeptService
{
    /**
     * 查询部门管理数据
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    public List<SysDept> selectDeptList(SysDept dept);

    /**
     * 查询部门树结构信息
     *
     * @param dept 部门信息
     * @return 部门树信息集合
     */
    public List<TreeSelect> selectDeptTreeList(SysDept dept);

    /**
     * 查询部门树数据（sys_depts 表，字段与表列一一对应）
     *
     * @return 部门树数据集合
     */
    public List<SysDeptVo> selectDeptTree();

    /**
     * 查询部门树数据（system/dept/list，可按 deptName/status 过滤，条件默认未启用）
     *
     * <p>使用 {@link SysDeptQuery} 承载查询参数，与 SysUser 风格保持一致。
     * 部门列表为树形结构，分页参数 pageNum/pageSize 仅作占位，不参与实际分页。</p>
     *
     * @param query 查询参数 BO
     * @return 部门树数据集合
     */
    public List<SysDeptVo> selectDeptVoListTree(SysDeptQuery query);

    /**
     * 根据条件分页查询部门列表（树形）
     *
     * <p>与 {@link #selectDeptVoListTree(SysDeptQuery)} 等价，提供与 SysUser 一致的命名。
     * 传入 {@link SysDeptQuery} 以避免散落的 @RequestParam。</p>
     *
     * @param query 查询参数 BO
     * @return 部门树数据集合
     */
    public List<SysDeptVo> findByConditions(SysDeptQuery query);

    /**
     * 导出：按查询条件全量查询（不分页、不构建树），返回 VO 列表以复用 @Excel 注解
     *
     * @param query 查询参数 BO
     * @return 部门平铺数据集合
     */
    public List<SysDeptVo> findForExport(SysDeptQuery query);

    /**
     * 构建前端所需要树结构
     * 
     * @param depts 部门列表
     * @return 树结构列表
     */
    public List<SysDept> buildDeptTree(List<SysDept> depts);

    /**
     * 构建前端所需要下拉树结构
     * 
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    public List<TreeSelect> buildDeptTreeSelect(List<SysDept> depts);

    /**
     * 根据角色ID查询部门树信息
     * 
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    public List<Long> selectDeptListByRoleId(Long roleId);

    /**
     * 根据部门ID查询信息
     * 
     * @param deptId 部门ID
     * @return 部门信息
     */
    public SysDeptVo selectDeptById(Long deptId);

    /**
     * 根据ID查询所有子部门（正常状态）
     * 
     * @param deptId 部门ID
     * @return 子部门数
     */
    public int selectNormalChildrenDeptById(Long deptId);

    /**
     * 是否存在部门子节点
     * 
     * @param deptId 部门ID
     * @return 结果
     */
    public boolean hasChildByDeptId(Long deptId);

    /**
     * 查询部门是否存在用户
     * 
     * @param deptId 部门ID
     * @return 结果 true 存在 false 不存在
     */
    public boolean checkDeptExistUser(Long deptId);

    /**
     * 校验部门名称是否唯一
     * 
     * @param dept 部门信息
     * @return 结果
     */
    public boolean checkDeptNameUnique(SysDeptVo dept);

    /**
     * 校验部门是否有数据权限
     * 
     * @param deptId 部门id
     */
    public void checkDeptDataScope(Long deptId);

    /**
     * 新增保存部门信息
     * 
     * @param dept 部门信息
     * @return 结果
     */
    public int insertDept(SysDeptVo dept);

    /**
     * 修改保存部门信息
     * 
     * @param dept 部门信息
     * @return 结果
     */
    public int updateDept(SysDeptVo dept);

    /**
     * 删除部门管理信息
     * 
     * @param deptId 部门ID
     * @return 结果
     */
    public int deleteDeptById(Long deptId);
}
