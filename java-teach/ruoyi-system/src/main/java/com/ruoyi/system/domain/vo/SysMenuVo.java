package com.ruoyi.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import java.util.Date;
import java.util.List;

/** 菜单管理树节点，字段对应 sys_menus。 */
@Data
public class SysMenuVo {
    private Long menuId;
    private Long parentId;
    private String menuName;
    private String title;
    private Integer sort;
    private String path;
    private String component;
    private String query;
    private String routeName;
    private String isFrame;
    private String isLink;
    private String menuType;
    private String isHide;
    private String isKeepAlive;
    private String isAffix;
    private String status;
    private String permission;
    private String icon;
    private String createBy;
    private String updateBy;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Date deleteTime;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<SysMenuVo> children;
}
