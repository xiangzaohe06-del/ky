package com.ruoyi;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.web.service.PermissionService;
import com.ruoyi.teach.controller.ProjectController;
import com.ruoyi.teach.controller.AcademicResourceController;
import com.ruoyi.teach.domain.dto.bo.*;
import com.ruoyi.teach.domain.entity.ProjectInfo;
import com.ruoyi.teach.mapper.ProjectInfoMapper;
import com.ruoyi.teach.service.IProjectInfoService;
import com.ruoyi.teach.service.impl.*;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ResearchAcceptanceTests {
    private final ProjectInfoMapper mapper=mock(ProjectInfoMapper.class);
    private final ResearchSupport support=mock(ResearchSupport.class);
    private final ProjectInfoServiceImpl service=new ProjectInfoServiceImpl(mapper,support);

    private void login(String... permissions) {
        SysUser user=new SysUser(2L); user.setUserName("reviewer");
        LoginUser principal=new LoginUser(2L,1L,user,new HashSet<>(Arrays.asList(permissions)));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal,null));
    }
    @BeforeEach void requestContext(){org.springframework.web.context.request.RequestContextHolder.setRequestAttributes(
        new org.springframework.web.context.request.ServletRequestAttributes(new org.springframework.mock.web.MockHttpServletRequest()));}
    @AfterEach void cleanup(){SecurityContextHolder.clearContext();org.springframework.web.context.request.RequestContextHolder.resetRequestAttributes();}
    private ProjectInfoBo valid() {
        ProjectInfoBo req=new ProjectInfoBo(); req.setPrjCode("KY-2026-001");req.setPrjName("项目");req.setPrjType(1L);
        req.setPrjStatus("进行中");req.setLeaderId(1L);req.setStartDate(java.sql.Date.valueOf("2026-01-01"));
        req.setEndDate(java.sql.Date.valueOf("2026-12-31"));req.setMoney(new BigDecimal("123.45"));return req;
    }
    @Test void rejectsInvalidProjectBeforeWriting() {
        ProjectInfoBo req=valid();req.setPrjName(" ");ProjectInfoBo blank=req;assertThrows(ServiceException.class,()->service.add(blank));
        req=valid();req.setMoney(new BigDecimal("-1"));ProjectInfoBo negative=req;assertThrows(ServiceException.class,()->service.add(negative));
        req=valid();req.setMoney(new BigDecimal("1.001"));ProjectInfoBo precision=req;assertThrows(ServiceException.class,()->service.add(precision));
        req=valid();req.setEndDate(java.sql.Date.valueOf("2025-01-01"));ProjectInfoBo dates=req;assertThrows(ServiceException.class,()->service.add(dates));
        req=valid();req.setPrjStatus("停用");ProjectInfoBo status=req;assertThrows(ServiceException.class,()->service.add(status));
        verifyNoInteractions(mapper,support);
    }
    @Test void rejectsDuplicateProjectCode() {
        when(mapper.countByCode("KY-2026-001",null)).thenReturn(1);
        assertThrows(ServiceException.class,()->service.add(valid()));verify(mapper,never()).insert(any());
    }
    @Test void rejectsImpossibleCalendarDatesInJson() {
        assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class, () ->
            new com.fasterxml.jackson.databind.ObjectMapper().readValue("{\"StartDate\":\"2026-02-31\"}",ProjectInfoBo.class));
    }
    @Test void loginUserSerializationNeverExposesPasswordOrSalt() throws Exception {
        com.ruoyi.teach.domain.entity.TeachUser user=new com.ruoyi.teach.domain.entity.TeachUser();
        user.setUsername("researcher");user.setPassword("private-hash");user.setSalt("private-salt");
        com.fasterxml.jackson.databind.JsonNode json=new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(user);
        assertFalse(json.has("password"));assertFalse(json.has("salt"));assertEquals("researcher",json.get("username").asText());
    }
    @Test void acceptsChinesePdfNamesAndRejectsTraversal(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        String previous=com.ruoyi.common.config.RuoYiConfig.getProfile();
        try {
            new com.ruoyi.common.config.RuoYiConfig().setProfile(dir.toString());
            java.nio.file.Files.createDirectories(dir.resolve("upload/2026/12/28"));
            java.nio.file.Files.write(dir.resolve("upload/2026/12/28/科研论文（终稿）.pdf"),new byte[]{1});
            ResearchSupport files=new ResearchSupport(mock(org.springframework.jdbc.core.JdbcTemplate.class));
            assertDoesNotThrow(()->files.validateFile("/profile/upload/2026/12/28/科研论文（终稿）.pdf",true));
            assertThrows(ServiceException.class,()->files.validateFile("/profile/upload/../private.pdf",true));
            assertThrows(ServiceException.class,()->files.validateFile("/profile/upload/2026/12/28/file.html",true));
        } finally {new com.ruoyi.common.config.RuoYiConfig().setProfile(previous);}
    }
    @Test void resolvesLeaderOnServerAndKeepsBudgetPrecision() {
        login("research:project:add");when(support.leaderName(1L)).thenReturn("真实负责人");when(mapper.insert(any())).thenReturn(1);
        ProjectInfoBo req=valid();req.setManager("伪造负责人");assertEquals(1,service.add(req));
        org.mockito.ArgumentCaptor<ProjectInfo> captured=org.mockito.ArgumentCaptor.forClass(ProjectInfo.class);
        verify(mapper).insert(captured.capture());assertEquals("真实负责人",captured.getValue().getManager());
        assertEquals(new BigDecimal("123.45"),captured.getValue().getMoney());
    }
    @Test void batchDeletionChecksEveryParentBeforeWriting() {
        when(mapper.lockById(anyInt())).thenAnswer(a->a.getArgument(0));when(mapper.countPapers(2)).thenReturn(1);
        assertThrows(ServiceException.class,()->service.removeBatch(Arrays.asList(1,2)));
        verify(mapper,never()).softDeleteByIds(anyList(),anyString());
    }
    @Test void rejectsUntrustedSortBeforeQuery() {
        ProjectInfoQuery query=new ProjectInfoQuery();query.setSortBy("CreateTime; DROP TABLE project_info");
        assertThrows(ServiceException.class,()->service.list(query));verifyNoInteractions(mapper);
    }
    @Test void methodSecurityRejectsReadOnlyUserForAllProjectWrites() {
        login("research:project:list");
        try(AnnotationConfigApplicationContext ctx=new AnnotationConfigApplicationContext(TestConfig.class)) {
            ProjectController controller=ctx.getBean(ProjectController.class);
            assertThrows(AccessDeniedException.class,()->controller.add(valid()));
            assertThrows(AccessDeniedException.class,()->controller.update(1,valid()));
            assertThrows(AccessDeniedException.class,()->controller.updateLegacy(valid()));
            assertThrows(AccessDeniedException.class,()->controller.delete(Collections.singletonList(1)));
            assertThrows(AccessDeniedException.class,()->controller.export(new ProjectInfoQuery()));
            verifyNoInteractions(ctx.getBean(IProjectInfoService.class));
        }
    }
    @Test void queryParametersBindAndReaderCanList() throws Exception {
        login("research:project:list");
        try(AnnotationConfigApplicationContext ctx=new AnnotationConfigApplicationContext(TestConfig.class)) {
            IProjectInfoService mocked=ctx.getBean(IProjectInfoService.class);when(mocked.list(any())).thenReturn(Collections.emptyList());
            MockMvcBuilders.standaloneSetup(ctx.getBean(ProjectController.class)).build().perform(get("/research/projects/list")
                .param("prjName","量子").param("prjType","1").param("prjStatus","进行中").param("sortBy","startDate").param("sortOrder","asc"))
                .andExpect(status().isOk());
            org.mockito.ArgumentCaptor<ProjectInfoQuery> captured=org.mockito.ArgumentCaptor.forClass(ProjectInfoQuery.class);
            verify(mocked).list(captured.capture());assertEquals("量子",captured.getValue().getPrjName());assertEquals("1",captured.getValue().getPrjType());
            assertEquals("startDate",captured.getValue().getSortBy());assertEquals("asc",captured.getValue().getSortOrder());
        }
    }
    @Test void paperMethodSecurityBlocksWritesAndUnprivilegedReads() {
        login("research:paper:list");
        try(AnnotationConfigApplicationContext ctx=new AnnotationConfigApplicationContext(TestConfig.class)) {
            AcademicResourceController controller=ctx.getBean(AcademicResourceController.class);
            assertThrows(AccessDeniedException.class,()->controller.add("paper",Collections.emptyMap()));
            assertThrows(AccessDeniedException.class,()->controller.update("paper",1L,Collections.emptyMap()));
            assertThrows(AccessDeniedException.class,()->controller.delete("paper",1L));
            login("research:project:list");assertThrows(AccessDeniedException.class,()->controller.detail("paper",1L));
            verifyNoInteractions(ctx.getBean(AcademicResourceService.class));
        }
    }

    @Configuration
    @EnableMethodSecurity
    static class TestConfig {
        @Bean(name="ss") PermissionService permissions(){return new PermissionService();}
        @Bean IProjectInfoService projects(){return mock(IProjectInfoService.class);}
        @Bean ResearchSupport support(){return mock(ResearchSupport.class);}
        @Bean AcademicResourceService papers(){return mock(AcademicResourceService.class);}
        @Bean ProjectController controller(IProjectInfoService projects,ResearchSupport support,AcademicResourceService papers){return new ProjectController(projects,support,papers);}
        @Bean AcademicResourceController academic(AcademicResourceService papers){return new AcademicResourceController(papers);}
    }
}
