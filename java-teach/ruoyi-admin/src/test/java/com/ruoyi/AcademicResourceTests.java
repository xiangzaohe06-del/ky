package com.ruoyi;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.teach.domain.model.AcademicResource;
import com.ruoyi.teach.service.impl.AcademicResourceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AcademicResourceTests {
    private final JdbcTemplate jdbc=mock(JdbcTemplate.class);
    private final AcademicResourceService service=new AcademicResourceService(jdbc);
    @AfterEach void clearUser() { SecurityContextHolder.clearContext(); }
    private void login(long id,String username) {
        SysUser user=new SysUser(id); user.setUserName(username);
        LoginUser principal=new LoginUser(id,1L,user,Collections.emptySet());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal,null));
    }
    private Map<String,Object> valid(String type) {
        Map<String,Object> data=new HashMap<>();
        for (AcademicResource.Field field:AcademicResource.get(type).fields) {
            if (field.type.equals("select")) data.put(field.key,field.options.get(0));
            else if (field.type.equals("date")) data.put(field.key,"2026-01-01");
            else if (field.type.equals("file")) data.put(field.key,"/profile/upload/2026/12/11/test.pdf");
            else if (field.required) data.put(field.key,"测试");
        }
        if (type.equals("student")) { data.put("studentNo","002026001"); data.put("grade","2026"); }
        return data;
    }
    @Test void rejectsUnsupportedResourceBeforeAnySql() {
        assertThrows(ServiceException.class,()->service.list("course; DROP TABLE sys_users", "",1,10));
        verifyNoInteractions(jdbc);
    }
    @Test void validatesRequiredLengthAndNumbersBeforeWriting() {
        Map<String,Object> paper=valid("paper"); paper.put("paperTitle","  ");
        assertThrows(ServiceException.class,()->service.save("paper",null,paper));
        paper.put("paperTitle",String.join("",Collections.nCopies(201,"字")));
        assertThrows(ServiceException.class,()->service.save("paper",null,paper));
        Map<String,Object> course=valid("course"); course.put("credit","-1");
        assertThrows(ServiceException.class,()->service.save("course",null,course));
        course.put("credit","2.5"); course.put("maxStudents",30); course.put("currentStudents",31);
        assertThrows(ServiceException.class,()->service.save("course",null,course));
        verifyNoInteractions(jdbc);
    }
    @Test void validatesDatesRegistrationAndLocalFiles() {
        Map<String,Object> patent=valid("patent"); patent.put("authorizationDate","2025-12-31");
        assertThrows(ServiceException.class,()->service.save("patent",null,patent));
        patent.put("authorizationDate",""); patent.put("status","已授权");
        assertThrows(ServiceException.class,()->service.save("patent",null,patent));
        Map<String,Object> copyright=valid("copyright"); copyright.put("status","已登记");
        assertThrows(ServiceException.class,()->service.save("copyright",null,copyright));
        Map<String,Object> schedule=valid("schedule"); schedule.put("fileUrl","https://example.com/file.pdf");
        assertThrows(ServiceException.class,()->service.save("schedule",null,schedule));
        schedule.put("fileUrl","/profile/upload/test.html");
        assertThrows(ServiceException.class,()->service.save("schedule",null,schedule));
        verifyNoInteractions(jdbc);
    }
    @Test void normalUsersListOnlyTheirOwnDataWithBoundSearchParameters() {
        login(2L,"teacher");
        service.list("paper","x' OR 1=1 --",1,10);
        ArgumentCaptor<String> sql=ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> args=ArgumentCaptor.forClass(Object[].class);
        verify(jdbc).queryForObject(sql.capture(),args.capture(),eq(Long.class));
        assertTrue(sql.getValue().contains("CreateBy=?"));
        assertFalse(sql.getValue().contains("OR 1=1"));
        assertEquals("teacher",args.getValue()[0]);
        assertTrue(Arrays.asList(args.getValue()).contains("x' OR 1=1 --"));
    }
    @Test void inaccessibleRecordCannotBeUpdatedOrDeleted() {
        login(2L,"teacher");
        assertThrows(ServiceException.class,()->service.save("paper",10L,valid("paper")));
        assertThrows(ServiceException.class,()->service.delete("paper",10L));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
    }
    @Test void studentValidationRejectsInvalidIdentityAndContactFieldsBeforeWriting() {
        String[][] invalid={{"studentNo","bad no"},{"studentNo","1"},{"grade","26"},
            {"phone","hello"},{"email","a@"},{"status","不存在的状态"},{"studentName","   "}};
        for (String[] pair:invalid) {
            Map<String,Object> student=valid("student"); student.put(pair[0],pair[1]);
            assertThrows(ServiceException.class,()->service.save("student",null,student),pair[0]);
        }
        verifyNoInteractions(jdbc);
    }
    @Test void studentFiltersStayBoundAndKeepOwnerScope() {
        login(2L,"teacher");
        Map<String,String> filters=new LinkedHashMap<>();
        filters.put("ClassName","A' OR 1=1 --"); filters.put("Grade","2026"); filters.put("Status","在读");
        service.list("student","",1,10,filters);
        ArgumentCaptor<String> sql=ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> args=ArgumentCaptor.forClass(Object[].class);
        verify(jdbc).queryForObject(sql.capture(),args.capture(),eq(Long.class));
        assertTrue(sql.getValue().contains("CreateBy=?"));
        assertTrue(sql.getValue().contains("`ClassName`=?"));
        assertFalse(sql.getValue().contains("OR 1=1"));
        assertArrayEquals(new Object[]{"teacher","A' OR 1=1 --","2026","在读"},args.getValue());
    }
    @Test void duplicateStudentNumberReturnsHelpfulMessage() {
        login(1L,"admin");
        when(jdbc.update(any(PreparedStatementCreator.class),any(KeyHolder.class)))
            .thenThrow(new DuplicateKeyException("duplicate"));
        ServiceException error=assertThrows(ServiceException.class,()->service.save("student",null,valid("student")));
        assertEquals("学号已存在，请勿重复录入",error.getMessage());
    }
}
