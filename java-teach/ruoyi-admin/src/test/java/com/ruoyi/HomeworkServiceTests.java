package com.ruoyi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.teach.service.impl.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HomeworkServiceTests {
    private final JdbcTemplate jdbc=mock(JdbcTemplate.class);
    private final AcademicResourceService resources=mock(AcademicResourceService.class);
    private final HomeworkFiles files=mock(HomeworkFiles.class);
    private final HomeworkService service=new HomeworkService(jdbc,resources,files,new ObjectMapper());
    private final String token=String.join("",Collections.nCopies(64,"a"));
    @AfterEach void clearUser() { SecurityContextHolder.clearContext(); }
    private void login() {
        SysUser user=new SysUser(2L); user.setUserName("teacher");
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(new LoginUser(2L,1L,user,Collections.emptySet()),null));
    }
    private Map<String,Object> map(Object... values) { Map<String,Object> result=new HashMap<>(); for(int i=0;i<values.length;i+=2) result.put((String)values[i],values[i+1]); return result; }
    private List<Map<String,Object>> row(Map<String,Object> value) { return Collections.singletonList(value); }
    private void studentContext(String taskState,String state,int version) {
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(row(map("taskId",1L)),
            row(map("id",1L,"state",taskState)),row(map("id",2L,"taskId",1L,"state",state,"version",version,"receiptToken",token,"attachmentIds","[]")));
    }
    @Test void teacherDetailsRespectOwnerBeforeReadingStudentWork() {
        login(); when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(Collections.emptyList());
        assertThrows(ServiceException.class,()->service.detail(9L,"","",1,20));
        ArgumentCaptor<String> sql=ArgumentCaptor.forClass(String.class);
        verify(jdbc).query(sql.capture(),any(Object[].class),any(RowMapper.class));
        assertTrue(sql.getValue().contains("t.CreateBy=?")); verifyNoInteractions(files);
    }
    @Test void publicInfoDoesNotReturnRosterReceiptOrPrivateAttachments() {
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(row(map("title","作业","attachmentIds","[]","createBy","teacher","id",1L)));
        Map<String,Object> result=service.publicInfo("abcd2345");
        for(String key:Arrays.asList("createBy","id","receiptToken","attachments","data")) assertFalse(result.containsKey(key));
    }
    @Test void mismatchedIdentityAndMissingReceiptCannotReadExistingWork() {
        Map<String,Object> task=map("id",1L,"state","open"),record=map("id",2L,"studentName","张三","receiptToken",token);
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(row(task),row(record));
        assertThrows(ServiceException.class,()->service.access("ABCD2345","0001","李四",token));
        reset(jdbc);
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(row(task),row(record));
        assertThrows(ServiceException.class,()->service.access("ABCD2345","0001","张三",null));
        verifyNoInteractions(files);
    }
    @Test void rejectsBlankOrUnauthorizedSubmissionBeforeAnyWrite() {
        assertThrows(ServiceException.class,()->service.submit(token," ",Collections.emptyList(),0));
        assertThrows(ServiceException.class,()->service.submit("invalid","正文",Collections.emptyList(),0));
        verifyNoInteractions(jdbc,files);
    }
    @Test void reviewedOrClosedAssignmentsCannotBeOverwritten() {
        studentContext("open","reviewed",1);
        assertThrows(ServiceException.class,()->service.submit(token,"新正文",Collections.emptyList(),1));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
        reset(jdbc); studentContext("closed","submitted",1);
        assertThrows(ServiceException.class,()->service.submit(token,"新正文",Collections.emptyList(),1));
        verifyNoInteractions(files);
    }
    @Test void staleSubmissionVersionCannotOverwriteNewerWork() {
        studentContext("open","submitted",2);
        assertThrows(ServiceException.class,()->service.submit(token,"新正文",Collections.emptyList(),1));
        verifyNoInteractions(files); verify(jdbc,never()).update(anyString(),any(Object[].class));
    }
    @Test void teacherCannotGradeAStaleVersionOrAnUnsubmittedWork() {
        login();
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(row(map("state","open","maxScore",100)),row(map("state","submitted","version",2)));
        assertThrows(ServiceException.class,()->service.review(1L,2L,1,new BigDecimal("90"),"评语"));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
        reset(jdbc);
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(row(map("state","open","maxScore",100)),row(map("state","pending","version",0)));
        assertThrows(ServiceException.class,()->service.review(1L,2L,0,new BigDecimal("90"),"评语"));
    }
    @Test void teacherReturnAndResetRequireExplicitReasons() {
        assertThrows(ServiceException.class,()->service.returnWork(1L,2L,1,48," "));
        assertThrows(ServiceException.class,()->service.returnWork(1L,2L,1,169,"需要修改"));
        assertThrows(ServiceException.class,()->service.resetAccess(1L,2L," "));
        verifyNoInteractions(jdbc);
    }
}
