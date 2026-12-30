package com.ruoyi.web.controller.system;

import java.util.List;

import com.ruoyi.system.domain.bo.SysDeptQuery;
import com.ruoyi.system.domain.vo.RoleDeptTreeVo;
import com.ruoyi.system.domain.vo.SysDeptVo;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.service.ISysDeptService;

/**
 * 部门信息
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/dept")
public class SysDeptController extends BaseController
{
    @Autowired
    private ISysDeptService deptService;

    /**
     * 获取部门列表
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/list")
    public AjaxResult list(SysDeptQuery query)
    {
        AjaxResult ajax = success(deptService.findByConditions(query));
        // 与接口约定的返回体保持一致：msg 固定为 success（AjaxResult 默认是“操作成功”）
        ajax.put(AjaxResult.MSG_TAG, "success");
        return ajax;
    }

    /**
     * 导出部门数据（写服务器临时文件，返回带 fileName 的 AjaxResult，供前端跳转 /common/download 下载）
     */
    @Log(title = "部门管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dept:export')")
    @GetMapping("/export")
    public AjaxResult export(SysDeptQuery query)
    {
        List<SysDeptVo> list = deptService.findForExport(query);
        ExcelUtil<SysDeptVo> util = new ExcelUtil<SysDeptVo>(SysDeptVo.class);
        // 写入服务器临时文件，返回带 fileName 的 AjaxResult，供前端跳转 /common/download 下载
        AjaxResult ajax = util.exportExcel(list, "部门数据");
        Object fileName = ajax.get("msg");

        //前端处理的是返回中的data
        ajax.put("data", fileName);
        return ajax;
    }

    /**
     * 查询部门列表（排除节点）
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/list/exclude/{deptId}")
    public AjaxResult excludeChild(@PathVariable(value = "deptId", required = false) Long deptId)
    {
        List<SysDept> depts = deptService.selectDeptList(new SysDept());
        depts.removeIf(d -> d.getDeptId().intValue() == deptId || ArrayUtils.contains(StringUtils.split(d.getAncestors(), ","), deptId + ""));
        return success(depts);
    }

    /**
     * 获取部门树列表（sys_depts 表，对应前端请求 system/dept/deptTree）
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/deptTree")
    public AjaxResult deptTree()
    {
        AjaxResult ajax = success(deptService.selectDeptTree());
        // 与接口约定的返回体保持一致：msg 固定为 success（AjaxResult 默认是“操作成功”）
        ajax.put(AjaxResult.MSG_TAG, "success");
        return ajax;
    }

    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/roleDeptTreeSelect")
    public AjaxResult roleDeptTreeSelect(@RequestParam Long roleId)
    {
        // 查询该角色已选中的部门（checkedKeys）
        List<Long> checkedKeys = deptService.selectDeptListByRoleId(roleId);
        // 查询部门树（全部部门）
        List<SysDeptVo> depts = deptService.selectDeptTree();

        RoleDeptTreeVo vo = new RoleDeptTreeVo(checkedKeys, depts);
        return AjaxResult.success(vo);
    }

    /**
     * 根据部门编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping(value = "/{deptId}")
    public AjaxResult getInfo(@PathVariable Long deptId)
    {
        deptService.checkDeptDataScope(deptId);
        return success(deptService.selectDeptById(deptId));
    }

    /**
     * 新增部门
     */
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    @Log(title = "部门管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysDeptVo dept)
    {
        if (!deptService.checkDeptNameUnique(dept))
        {
            return error("新增部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        dept.setCreateBy(getUsername());
        return toAjax(deptService.insertDept(dept));
    }

    /**
     * 修改部门
     */
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysDeptVo dept)
    {
        Long deptId = dept.getDeptId();
        deptService.checkDeptDataScope(deptId);
        if (!deptService.checkDeptNameUnique(dept))
        {
            return error("修改部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        else if (dept.getParentId().equals(deptId))
        {
            return error("修改部门'" + dept.getDeptName() + "'失败，上级部门不能是自己");
        }
        else if (StringUtils.equals(UserConstants.DEPT_DISABLE, dept.getStatus()) && deptService.selectNormalChildrenDeptById(deptId) > 0)
        {
            return error("该部门包含未停用的子部门！");
        }
        dept.setUpdateBy(getUsername());
        return toAjax(deptService.updateDept(dept));
    }

    /**
     * 删除部门
     */
    @PreAuthorize("@ss.hasPermi('system:dept:delete')")
    @Log(title = "部门管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{deptId}")
    public AjaxResult remove(@PathVariable Long deptId)
    {
        if (deptService.hasChildByDeptId(deptId))
        {
            return warn("存在下级部门,不允许删除");
        }
        if (deptService.checkDeptExistUser(deptId))
        {
            return warn("部门存在用户,不允许删除");
        }
        deptService.checkDeptDataScope(deptId);
        return toAjax(deptService.deleteDeptById(deptId));
    }
}
