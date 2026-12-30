package com.ruoyi.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

/**
 * 菜单树返回对象 sys_menus（/system/menu/list）
 *
 * @author ruoyi
 */
public class MenuSelectVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 菜单ID */
    @JsonProperty("menuId")
    private Long menuId;

    /** 菜单名称 */
    @JsonProperty("menuName")
    private String menuName;

    /** 子菜单 */
    @JsonProperty("children")
    private List<MenuSelectVo> children;

    public Long getMenuId()
    {
        return menuId;
    }

    public void setMenuId(Long menuId)
    {
        this.menuId = menuId;
    }

    public String getMenuName()
    {
        return menuName;
    }

    public void setMenuName(String menuName)
    {
        this.menuName = menuName;
    }


    public List<MenuSelectVo> getChildren()
    {
        return children;
    }

    public void setChildren(List<MenuSelectVo> children)
    {
        this.children = children;
    }
}
