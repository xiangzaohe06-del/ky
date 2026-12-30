package com.ruoyi.system.domain.bo;

import java.io.Serializable;
import java.util.Date;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.xss.Xss;
import com.ruoyi.system.domain.vo.SysUserVo;
import io.github.linpeilie.annotations.AutoMapper;

/**
 * 用户信息业务对象 sys_users
 *
 * <p>用于接收前端新增/修改用户的请求参数。</p>
 *
 * @author ruoyi
 */
@AutoMapper(target = SysUser.class)
public class SysUserBo implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 用户ID（修改时必填） */
    @JsonProperty("userId")
    private Long userId;

    /** 用户昵称 */
    @Xss(message = "用户昵称不能包含脚本字符")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    @JsonProperty("nickName")
    private String nickName;

    /** 手机号码 */
    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    @JsonProperty("phone")
    private String phone;

    /** 角色ID */
    @JsonProperty("roleId")
    private Long roleId;

    /** 盐值（一般由后端生成，前端可不传） */
    @JsonProperty("salt")
    private String salt;

    /** 用户头像 */
    @JsonProperty("avatar")
    private String avatar;

    /** 用户性别 */
    @JsonProperty("sex")
    private String sex;

    /** 用户邮箱 */
    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    @JsonProperty("email")
    private String email;

    /** 部门ID */
    @JsonProperty("deptId")
    private Long deptId;

    /** 岗位ID */
    @JsonProperty("postId")
    private Long postId;

    /** 备注 */
    @Size(min = 0, max = 255, message = "备注长度不能超过255个字符")
    @JsonProperty("remark")
    private String remark;

    /** 帐号状态（0正常 1停用） */
    @JsonProperty("status")
    private String status;

    /** 用户账号 */
    @Xss(message = "用户账号不能包含脚本字符")
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
    @JsonProperty("username") //前端来的
    private String userName; //为了能和实体类转换

    /** 密码 */
    @Size(min = 0, max = 128, message = "密码长度不能超过128个字符")
    @JsonProperty("password")
    private String password;

    /** 角色组（varchar，逗号分隔，如 "1,2,3"） */
    @JsonProperty("roleIds")
    private String roleIds;

    /** 岗位组（varchar，逗号分隔，如 "1,2,3"） */
    @JsonProperty("postIds")
    private String postIds;

    /** 更新者 */
    @JsonProperty("updateBy")
    private String updateBy;

    /** 创建者 */
    @JsonProperty("createBy")
    private String createBy;

    public SysUserBo()
    {
    }

    public SysUserBo(Long userId)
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

    public String getUsername()
    {
        return userName;
    }

    public void setUsername(String username)
    {
        this.userName = username;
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
    public String getUpdateBy()
    {
        return updateBy;
    }

    public void setUpdateBy(String updateBy)
    {
        this.updateBy = updateBy;
    }

    public String getCreateBy()
    {
        return createBy;
    }

    public void setCreateBy(String createBy)
    {
        this.createBy = createBy;
    }

    /**
     * 将 common 模块的 SysUser 转换为 SysUserBo
     *
     * <p>注意：SysUser 中的 userName 对应 Bo 的 username 字段，需手动映射。</p>
     *
     * @param user 源对象
     * @return 转换后的 VO，若入参为 null 则返回 null
     */
    public static SysUserBo from(SysUser user)
    {
        if (user == null)
        {
            return null;
        }
        SysUserBo bo = new SysUserBo(user.getUserId());
        bo.setNickName(user.getNickName());
        bo.setPhone(user.getPhone());
        bo.setRoleId(user.getRoleId());
        bo.setSalt(user.getSalt());
        bo.setAvatar(user.getAvatar());
        bo.setSex(user.getSex());
        bo.setEmail(user.getEmail());
        bo.setDeptId(user.getDeptId());
        bo.setPostId(user.getPostId());
        bo.setCreateBy(user.getCreateBy());
        bo.setUpdateBy(user.getUpdateBy());
        bo.setRemark(user.getRemark());
        bo.setStatus(user.getStatus());
        // 注意字段名差异：SysUser.userName -> SysUserVo.username
        bo.setUsername(user.getUserName());
        bo.setPassword(user.getPassword());
        bo.setRoleIds(user.getRoleIds());
        bo.setPostIds(user.getPostIds());
        return bo;
    }

    /**
     * 批量转换
     */
    public static java.util.List<SysUserBo> fromList(java.util.List<SysUser> users)
    {
        if (users == null)
        {
            return java.util.Collections.emptyList();
        }
        return users.stream().map(SysUserBo::from).collect(java.util.stream.Collectors.toList());
    }
}

