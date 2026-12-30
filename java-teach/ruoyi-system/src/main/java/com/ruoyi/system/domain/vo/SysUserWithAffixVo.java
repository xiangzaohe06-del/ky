package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.system.domain.SysPost;

/**
 * 用户 + 角色/岗位附属信息返回对象
 *
 * <p>把 SysUserVo 的所有字段提升到本类顶层，并附加 posts、roles 列表，
 * 使得返回的 data 内部既包含用户信息，也包含其岗位、角色明细。</p>
 *
 * @author ruoyi
 */
public class SysUserWithAffixVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 用户基础信息（复用 SysUserVo） */
    @JsonProperty("data")
    private SysUserVo data;

    /** 岗位组（varchar，逗号分隔，如 "1,3"） */
    @JsonProperty("postIds")
    private String postIds;

    /** 角色组（varchar，逗号分隔，如 "2,3"） */
    @JsonProperty("roleIds")
    private String roleIds;

    /** 岗位明细列表 */
    @JsonProperty("posts")
    private List<SysPost> posts;

    /** 角色明细列表 */
    @JsonProperty("roles")
    private List<SysRole> roles;

    public SysUserWithAffixVo()
    {
    }

    public SysUserWithAffixVo(SysUserVo data)
    {
        this.data = data;
    }

    public SysUserVo getData()
    {
        return data;
    }

    public void setData(SysUserVo data)
    {
        this.data = data;
    }

    public String getPostIds()
    {
        return postIds;
    }

    public void setPostIds(String postIds)
    {
        this.postIds = postIds;
    }

    public String getRoleIds()
    {
        return roleIds;
    }

    public void setRoleIds(String roleIds)
    {
        this.roleIds = roleIds;
    }

    public List<SysPost> getPosts()
    {
        return posts;
    }

    public void setPosts(List<SysPost> posts)
    {
        this.posts = posts;
    }

    public List<SysRole> getRoles()
    {
        return roles;
    }

    public void setRoles(List<SysRole> roles)
    {
        this.roles = roles;
    }
}