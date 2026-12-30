package com.ruoyi.web.controller.system;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.ruoyi.system.domain.vo.MenuSelectVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysMenu;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysMenuService;

/**
 * 菜单信息
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/menu")
public class SysMenuController extends BaseController
{
    @Autowired
    private ISysMenuService menuService;

    /**
     * 获取菜单列表
     */
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    @GetMapping("/list")
    public AjaxResult list(SysMenu menu)
    {
        // 旧实现：基于 SysMenu（列与本库 sys_menus 不符），保留注释供参考
        // List<SysMenu> menus = menuService.selectMenuList(menu, getUserId());
        // return success(menus);
        String menuName = menu == null ? null : menu.getMenuName();
        String status = menu == null ? null : menu.getStatus();
        AjaxResult ajax = AjaxResult.success(menuService.selectMenuVoTree(menuName, status));
        ajax.put(AjaxResult.MSG_TAG, "success");
        return ajax;
    }

    /**
     * 根据菜单编号获取详细信息
     *
     * 限定为数字，避免 /system/menu/xxx 这类写错的路径被本映射吞掉，
     * 从而报出“参数[menuId]要求类型为 Long，但输入值为 xxx”这种难以定位的错误
     */
    @PreAuthorize("@ss.hasPermi('system:menu:query')")
    @GetMapping(value = "/{menuId:\\d+}")
    public AjaxResult getInfo(@PathVariable Long menuId)
    {
        return success(menuService.selectMenuById(menuId));
    }

    /**
     * 获取菜单下拉树列表
     *
     * 请求：GET /system/menu/menuTreeSelect
     * 兼容：GET /system/menu/treeselect（旧版本/其他端调用）
     */
    @GetMapping(value = { "/menuTreeSelect", "/menuTreeselect", "/treeselect", "/treeSelect" })
    public AjaxResult menuTreeSelect(SysMenu menu)
    {
        List<MenuSelectVo> menus = menuService.selectMenuList(menu, getUserId());
        AjaxResult ajax = AjaxResult.success(menus);
        // 与接口约定的返回体保持一致：msg 固定为 success（AjaxResult 默认是“操作成功”）
        ajax.put(AjaxResult.MSG_TAG, "success");
        return ajax;
    }

    /**
     * 加载对应角色菜单列表树
     *
     * 请求：GET /system/menu/roleMenuTreeSelect?roleId=1
     * 兼容：GET /system/menu/roleMenuTreeselect/{roleId}（旧版本/其他端调用）
     */
    @GetMapping(value = { "/roleMenuTreeSelect", "/roleMenuTreeselect",
            "/roleMenuTreeSelect/{roleId}", "/roleMenuTreeselect/{roleId}" })
    public AjaxResult roleMenuTreeSelect(
            @RequestParam(value = "roleId", required = false) Long roleId,
            @PathVariable(value = "roleId", required = false) Long pathRoleId)
    {
        Long checkedRoleId = roleId != null ? roleId : pathRoleId;
        if (checkedRoleId == null)
        {
            return error("角色ID(roleId)为空!");
        }

        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("checkedKeys", menuService.selectMenuListByRoleId(checkedRoleId));
        data.put("menus", menuService.selectMenuList(new SysMenu(), getUserId()));

        AjaxResult ajax = AjaxResult.success(data);
        // 与接口约定的返回体保持一致：msg 固定为 success（AjaxResult 默认是“操作成功”）
        ajax.put(AjaxResult.MSG_TAG, "success");
        return ajax;
    }

    /**
     * 新增菜单
     */
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@Validated @RequestBody SysMenu menu)
    {
        if (!menuService.checkMenuNameUnique(menu))
        {
            return error("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath()))
        {
            return error("新增菜单'" + menu.getMenuName() + "'失败，地址必须以http(s)://开头");
        }
        menu.setCreateBy(getUsername());
        return toAjax(menuService.insertMenu(menu));
    }

    /**
     * 修改菜单
     */
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PutMapping("/update")
    public AjaxResult edit(@Validated @RequestBody SysMenu menu)
    {
        if (!menuService.checkMenuNameUnique(menu))
        {
            return error("修改菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath()))
        {
            return error("修改菜单'" + menu.getMenuName() + "'失败，地址必须以http(s)://开头");
        }
        else if (menu.getMenuId().equals(menu.getParentId()))
        {
            return error("修改菜单'" + menu.getMenuName() + "'失败，上级菜单不能选择自己");
        }
        menu.setUpdateBy(getUsername());
        return toAjax(menuService.updateMenu(menu));
    }

    /**
     * 删除菜单
     */
    @PreAuthorize("@ss.hasPermi('system:menu:delete')")
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @PostMapping("/delete")
    public AjaxResult delete(@Validated @RequestBody Long menuId)
    {
        if (menuService.hasChildByMenuId(menuId))
        {
            return warn("存在子菜单,不允许删除");
        }
        if (menuService.checkMenuExistRole(menuId))
        {
            return warn("菜单已分配,不允许删除");
        }
        return toAjax(menuService.deleteMenuById(menuId));
    }
}