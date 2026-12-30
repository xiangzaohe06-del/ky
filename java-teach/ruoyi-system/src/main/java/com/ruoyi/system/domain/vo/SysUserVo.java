package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.domain.entity.SysUser;

/**
 * 用户信息返回对象 sys_users
 *
 * <p>字段与 sys_users 表列一一对应，仅用于接口返回，不参与框架登录/权限逻辑。
 * 注意：role_ids、post_ids 在库中为 varchar，故此处为 String（如 "1"）。</p>
 *
 * @author ruoyi
 */
public class SysUserVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @JsonProperty("userId")
    private Long userId;

    /** 用户昵称 */
    @JsonProperty("nickName")
    private String nickName;

    /** 手机号码 */
    @JsonProperty("phone")
    private String phone;

    /** 角色ID */
    @JsonProperty("roleId")
    private Long roleId;

    /** 盐值 */
    @JsonProperty("salt")
    private String salt;

    /** 用户头像 */
    @JsonProperty("avatar")
    private String avatar;

    /** 用户性别 */
    @JsonProperty("sex")
    private String sex;

    /** 用户邮箱 */
    @JsonProperty("email")
    private String email;

    /** 部门ID */
    @JsonProperty("deptId")
    private Long deptId;

    /** 岗位ID */
    @JsonProperty("postId")
    private Long postId;

    /** 创建者 */
    @JsonProperty("createBy")
    private String createBy;

    /** 更新者 */
    @JsonProperty("updateBy")
    private String updateBy;

    /** 备注 */
    @JsonProperty("remark")
    private String remark;

    /** 帐号状态（0正常 1停用） */
    @JsonProperty("status")
    private String status;

    /** 创建时间 */
    @JsonProperty("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonProperty("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 删除时间 */
    @JsonProperty("delete_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    private Date deleteTime;

    /** 用户账号 */
    @JsonProperty("username")
    private String username;

    /** 密码 */
    @JsonProperty("password")
    private String password;

    /** 角色组（varchar，逗号分隔，如 "1"） */
    @JsonProperty("roleIds")
    private String roleIds;

    /** 岗位组（varchar，逗号分隔，如 "1"） */
    @JsonProperty("postIds")
    private String postIds;

    public SysUserVo(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public Long getRoleId()
    {
        return roleId;
    }

    public void setRoleId(Long roleId)
    {
        this.roleId = roleId;
    }

    public String getSalt()
    {
        return salt;
    }

    public void setSalt(String salt)
    {
        this.salt = salt;
    }

    public String getAvatar()
    {
        return avatar;
    }

    public void setAvatar(String avatar)
    {
        this.avatar = avatar;
    }

    public String getSex()
    {
        return sex;
    }

    public void setSex(String sex)
    {
        this.sex = sex;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }

    public Long getPostId()
    {
        return postId;
    }

    public void setPostId(Long postId)
    {
        this.postId = postId;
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

    public String getRemark()
    {
        return remark;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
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

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }

    public String getRoleIds()
    {
        return roleIds;
    }

    public void setRoleIds(String roleIds)
    {
        this.roleIds = roleIds;
    }

    public String getPostIds()
    {
        return postIds;
    }

    public void setPostIds(String postIds)
    {
        this.postIds = postIds;
    }

    public static boolean isAdmin(Long userId)
    {
        return userId != null && 1L == userId;
    }

    /**
     * 将 common 模块的 SysUser 转换为 SysUserVo
     *
     * <p>注意：SysUser 中的 userName 对应 Vo 的 username 字段，需手动映射。</p>
     *
     * @param user 源对象
     * @return 转换后的 VO，若入参为 null 则返回 null
     */
    public static SysUserVo from(SysUser user)
    {
        if (user == null)
        {
            return null;
        }
        SysUserVo vo = new SysUserVo(user.getUserId());
        vo.setNickName(user.getNickName());
        vo.setPhone(user.getPhone());
        vo.setRoleId(user.getRoleId());
        vo.setSalt(user.getSalt());
        vo.setAvatar(user.getAvatar());
        vo.setSex(user.getSex());
        vo.setEmail(user.getEmail());
        vo.setDeptId(user.getDeptId());
        vo.setPostId(user.getPostId());
        vo.setCreateBy(user.getCreateBy());
        vo.setUpdateBy(user.getUpdateBy());
        vo.setRemark(user.getRemark());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        vo.setUpdateTime(user.getUpdateTime());
        vo.setDeleteTime(user.getDeleteTime());
        // 注意字段名差异：SysUser.userName -> SysUserVo.username
        vo.setUsername(user.getUserName());
        vo.setPassword(user.getPassword());
        vo.setRoleIds(user.getRoleIds());
        vo.setPostIds(user.getPostIds());
        return vo;
    }

    /**
     * 批量转换
     */
    public static java.util.List<SysUserVo> fromList(java.util.List<SysUser> users)
    {
        if (users == null)
        {
            return java.util.Collections.emptyList();
        }
        return users.stream().map(SysUserVo::from).collect(java.util.stream.Collectors.toList());
    }
}
