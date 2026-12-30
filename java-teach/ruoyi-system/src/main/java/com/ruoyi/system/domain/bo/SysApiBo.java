package com.ruoyi.system.domain.bo;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 系统 API 信息，对应接口列表中的一条记录
 *
 * @author ruoyi
 */
public class SysApiBo implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    private Long id;

    /** API 分组，如 user */
    private String apiGroup;

    /** 接口描述，如 查询用户列表（分页） */
    private String description;

    /** 资源路径，如 /system/user/list */
    private String path;

    /** 请求方法，如 GET/POST/PUT/DELETE */
    private String method;

    /** 创建时间 */
    private String createTime;

    /** 更新时间 */
    private String updateTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getApiGroup()
    {
        return apiGroup;
    }

    public void setApiGroup(String apiGroup)
    {
        this.apiGroup = apiGroup;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    @NotBlank(message = "资源路径不能为空")
    public String getPath()
    {
        return path;
    }

    public void setPath(String path)
    {
        this.path = path;
    }

    @NotBlank(message = "请求方法不能为空")
    public String getMethod()
    {
        return method;
    }

    public void setMethod(String method)
    {
        this.method = method;
    }

    public String getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(String createTime)
    {
        this.createTime = createTime;
    }

    public String getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(String updateTime)
    {
        this.updateTime = updateTime;
    }
}