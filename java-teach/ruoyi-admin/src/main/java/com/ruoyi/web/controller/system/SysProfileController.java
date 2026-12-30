package com.ruoyi.web.controller.system;

import java.util.Map;

import com.ruoyi.system.domain.bo.SysUserBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.MimeTypeUtils;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.ISysUserService;

/**
 * 个人信息 业务处理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/user/profile")
public class SysProfileController extends BaseController
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private TokenService tokenService;

    /**
     * 个人信息
     */
    @GetMapping
    public AjaxResult profile()
    {
        LoginUser loginUser = getLoginUser();
        SysUser user = loginUser.getUser();
        Map<String, Object> profile = new java.util.LinkedHashMap<>();
        profile.put("userId", user.getUserId());
        profile.put("userName", user.getUserName());
        profile.put("nickName", user.getNickName());
        profile.put("email", user.getEmail());
        profile.put("phone", user.getPhone());
        profile.put("sex", user.getSex());
        profile.put("avatar", user.getAvatar());
        AjaxResult ajax = AjaxResult.success(profile);
        ajax.put("roleGroup", userService.selectUserRoleGroup(loginUser.getUsername()));
        ajax.put("postGroup", userService.selectUserPostGroup(loginUser.getUsername()));
        return ajax;
    }

    /**
     * 修改用户
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult updateProfile(@RequestBody SysUser user)
    {
        LoginUser loginUser = getLoginUser();
        SysUser currentUser = loginUser.getUser();
        SysUserBo userBo = new SysUserBo(currentUser.getUserId());
        if (StringUtils.isBlank(user.getNickName()) || user.getNickName().length() > 30
            || !java.util.Arrays.asList("0", "1", "2").contains(user.getSex()))
        {
            return error("请填写昵称并选择有效性别");
        }
        if ((StringUtils.isNotEmpty(user.getPhone()) && !user.getPhone().matches("1[0-9]{10}"))
            || (StringUtils.isNotEmpty(user.getEmail()) && (user.getEmail().length() > 50
                || !user.getEmail().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))))
        {
            return error("手机号码或邮箱格式不正确");
        }
        userBo.setNickName(user.getNickName().trim());
        userBo.setEmail(user.getEmail());
        userBo.setPhone(user.getPhone());
        userBo.setSex(user.getSex());
        if (StringUtils.isNotEmpty(user.getPhone()) && !userService.checkPhoneUnique(userBo))
        {
            return error("修改用户'" + loginUser.getUsername() + "'失败，手机号码已存在");
        }
        if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(userBo))
        {
            return error("修改用户'" + loginUser.getUsername() + "'失败，邮箱账号已存在");
        }
        if (userService.updateUserProfile(userBo) > 0)
        {
            currentUser.setNickName(userBo.getNickName());
            currentUser.setEmail(userBo.getEmail());
            currentUser.setPhone(userBo.getPhone());
            currentUser.setSex(userBo.getSex());
            // 更新缓存用户信息
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改个人信息异常，请联系管理员");
    }

    /**
     * 重置密码
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE, isSaveRequestData = false)
    @PutMapping("/updatePwd")
    public AjaxResult updatePwd(@RequestBody Map<String, String> params)
    {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (StringUtils.isEmpty(oldPassword) || newPassword == null || !newPassword.matches("[\\x21-\\x7E]{8,20}"))
        {
            return error("新密码须为8～20位非空格英文字母、数字或符号，旧密码不能为空");
        }
        LoginUser loginUser = getLoginUser();
        String userName = loginUser.getUsername();
        String password = loginUser.getPassword();
        boolean matches = password != null && (password.startsWith("$2")
            ? SecurityUtils.matchesPassword(oldPassword, password)
            : org.apache.commons.codec.digest.DigestUtils.md5Hex(oldPassword).equalsIgnoreCase(password));
        if (!matches)
        {
            return error("修改密码失败，旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, password))
        {
            return error("新密码不能与旧密码相同");
        }
        newPassword = SecurityUtils.encryptPassword(newPassword);
        if (userService.resetUserPwd(userName, newPassword) > 0)
        {
            // 更新缓存用户密码
            loginUser.getUser().setPassword(newPassword);
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改密码异常，请联系管理员");
    }

    /**
     * 头像上传
     */
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    public AjaxResult avatar(@RequestParam("avatarfile") MultipartFile file) throws Exception
    {
        if (!file.isEmpty())
        {
            LoginUser loginUser = getLoginUser();
            String avatar = FileUploadUtils.upload(RuoYiConfig.getAvatarPath(), file, MimeTypeUtils.IMAGE_EXTENSION);
            if (userService.updateUserAvatar(loginUser.getUsername(), avatar))
            {
                AjaxResult ajax = AjaxResult.success();
                ajax.put("imgUrl", avatar);
                // 更新缓存用户头像
                loginUser.getUser().setAvatar(avatar);
                tokenService.setLoginUser(loginUser);
                return ajax;
            }
        }
        return error("上传图片异常，请联系管理员");
    }
}
