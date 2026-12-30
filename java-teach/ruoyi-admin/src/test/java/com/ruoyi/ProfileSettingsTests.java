package com.ruoyi;

import com.ruoyi.web.controller.system.SysProfileController;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.domain.bo.SysUserBo;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Map;
import java.util.Collections;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class ProfileSettingsTests {
    @Test void profileDoesNotExposePassword() {
        SysProfileController controller = spy(new SysProfileController());
        ISysUserService service = mock(ISysUserService.class);
        ReflectionTestUtils.setField(controller, "userService", service);
        LoginUser login = new LoginUser(); SysUser user = new SysUser();
        user.setUserName("test"); user.setPassword("private-hash"); login.setUser(user);
        doReturn(login).when(controller).getLoginUser();
        Map<?,?> data = (Map<?,?>)controller.profile().get("data");
        assertFalse(data.containsKey("password")); assertEquals("test", data.get("userName"));
    }
    @Test void savesNewFieldsAndLeavesCacheUntouchedOnFailure() {
        SysProfileController controller = spy(new SysProfileController());
        ISysUserService service = mock(ISysUserService.class);
        ReflectionTestUtils.setField(controller,"userService",service);
        ReflectionTestUtils.setField(controller,"tokenService",mock(TokenService.class));
        SysUser old = new SysUser(); old.setUserName("test"); old.setNickName("before");
        LoginUser login = new LoginUser(); login.setUser(old); doReturn(login).when(controller).getLoginUser();
        SysUser input = new SysUser(); input.setNickName("after"); input.setSex("2"); input.setEmail(""); input.setPhone("");
        when(service.updateUserProfile(any(SysUserBo.class))).thenAnswer(call -> {
            assertEquals("after", ((SysUserBo)call.getArgument(0)).getNickName()); return 0;
        });
        assertEquals(500, controller.updateProfile(input).get("code")); assertEquals("before",old.getNickName());
        when(service.updateUserProfile(any(SysUserBo.class))).thenReturn(1);
        assertEquals(200,controller.updateProfile(input).get("code")); assertEquals("after",old.getNickName());
    }
    @Test void missingPasswordIsRejectedBeforeDatabaseUse() {
        assertEquals(500,new SysProfileController().updatePwd(Collections.emptyMap()).get("code"));
    }
}
