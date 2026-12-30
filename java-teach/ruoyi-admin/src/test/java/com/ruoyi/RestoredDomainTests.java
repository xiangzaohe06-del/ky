package com.ruoyi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.bo.RoleAddUpdate;
import com.ruoyi.system.domain.vo.SysConfigVo;
import com.ruoyi.system.domain.vo.SysMenuVo;
import com.ruoyi.system.domain.vo.SysRoleVo;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import com.ruoyi.system.domain.bo.RoleAddUpdateToSysRoleMapper;
import com.ruoyi.teach.domain.dto.bo.FalldownDeviceBo;
import com.ruoyi.teach.domain.dto.bo.FalldownDeviceBoToFalldownDeviceMapper;
import com.ruoyi.teach.domain.entity.FalldownDevice;
import com.ruoyi.teach.domain.entity.FalldownDeviceToFalldownDeviceVoMapper;
import com.ruoyi.teach.domain.dto.vo.FalldownDeviceVo;
import com.ruoyi.common.core.domain.entity.SysMenu;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

/** 检查恢复对象与现有 JSON、实体映射间的边界。 */
class RestoredDomainTests {
    @Test
    void roleRequestMapsMenuListToEntityArray() throws Exception {
        RoleAddUpdate request = new ObjectMapper().readValue(
                "{\"roleId\":2,\"roleName\":\"教师\",\"roleKey\":\"teacher\","
                + "\"roleSort\":1,\"menuIds\":[1,3],\"apiIds\":[{\"path\":\"/teach/*\",\"method\":\"GET\"}]}",
                RoleAddUpdate.class);
        SysRole role = Mappers.getMapper(RoleAddUpdateToSysRoleMapper.class).convert(request);
        assertEquals("teacher", role.getRoleKey());
        assertArrayEquals(new Long[]{1L, 3L}, role.getMenuIds());
        assertEquals("GET", request.getApiIds().get(0).getMethod());
    }

    @Test
    void returnedRolesAndConfigsPreserveAuditFieldsAndHandleNulls() {
        SysRole role = new SysRole(2L);
        role.setRoleKey("teacher");
        role.setCreateTime(new Date(123456000L));
        SysRoleVo vo = SysRoleVo.fromList(Arrays.asList(role)).get(0);
        assertEquals(role.getRoleId(), vo.getRoleId());
        assertEquals(role.getCreateTime(), vo.getCreateTime());
        assertNull(SysRoleVo.from(null));
        assertTrue(SysRoleVo.fromList(null).isEmpty());
        SysConfig config = new SysConfig();
        config.setConfigKey("site.name");
        config.setIsFrontend("1");
        SysConfigVo configVo = SysConfigVo.from(config);
        assertEquals("site.name", configVo.getConfigKey());
        assertEquals("1", configVo.getIsFrontend());
        assertTrue(SysConfigVo.fromList(null).isEmpty());
    }

    @Test
    void menuLeavesOmitChildrenAndBranchesKeepThem() throws Exception {
        ObjectMapper json = new ObjectMapper();
        SysMenuVo parent = new SysMenuVo();
        parent.setMenuId(1L);
        SysMenuVo child = new SysMenuVo();
        child.setMenuId(2L);
        assertFalse(json.readTree(json.writeValueAsString(child)).has("children"));
        parent.setChildren(Arrays.asList(child));
        assertEquals(2L, json.readTree(json.writeValueAsString(parent))
                .get("children").get(0).get("menuId").asLong());
    }

    @Test
    void deviceRequestAndResponseUseFrontendContactPhonesField() throws Exception {
        ObjectMapper json = new ObjectMapper();
        FalldownDeviceBo request = json.readValue(
                "{\"Id\":5,\"DeviceCode\":\"alarm-5\",\"ContactPhones\":\"13800000000\"}",
                FalldownDeviceBo.class);
        FalldownDevice device = Mappers.getMapper(FalldownDeviceBoToFalldownDeviceMapper.class).convert(request);
        FalldownDeviceVo vo = Mappers.getMapper(FalldownDeviceToFalldownDeviceVoMapper.class).convert(device);
        assertEquals("alarm-5", vo.getDeviceCode());
        assertEquals("13800000000", json.readTree(json.writeValueAsString(vo)).get("ContactPhones").asText());
    }

    @Test
    void menuListStatementUsesRestoredVoAndStatusFilter() throws Exception {
        Configuration config = new Configuration();
        config.getTypeAliasRegistry().registerAlias("SysMenu", SysMenu.class);
        String resource = "mapper/system/SysMenuMapper.xml";
        try (InputStream xml = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(xml);
            new XMLMapperBuilder(xml, config, resource, config.getSqlFragments()).parse();
        }
        String statement = "com.ruoyi.system.mapper.SysMenuMapper.selectMenuVoList";
        assertEquals(SysMenuVo.class, config.getMappedStatement(statement).getResultMaps().get(0).getType());
        Map<String, Object> filters = new HashMap<>();
        filters.put("menuName", "系统");
        filters.put("status", "0");
        String sql = config.getMappedStatement(statement).getBoundSql(filters).getSql().toLowerCase();
        assertTrue(sql.contains("delete_time is null"));
        assertTrue(sql.contains("status ="));
    }
}
