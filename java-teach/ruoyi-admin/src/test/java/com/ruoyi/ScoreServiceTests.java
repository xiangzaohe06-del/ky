package com.ruoyi;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.teach.domain.dto.bo.ScoreRequest;
import com.ruoyi.teach.service.impl.AcademicResourceService;
import com.ruoyi.teach.service.impl.ScoreService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScoreServiceTests {
    private final JdbcTemplate jdbc=mock(JdbcTemplate.class);
    private final AcademicResourceService resources=mock(AcademicResourceService.class);
    private final ScoreService service=new ScoreService(jdbc,resources);
    @AfterEach void clearUser() { SecurityContextHolder.clearContext(); }
    private void login(long id,String username) {
        SysUser user=new SysUser(id); user.setUserName(username);
        LoginUser principal=new LoginUser(id,1L,user,Collections.emptySet());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal,null));
    }
    private ScoreRequest request() {
        ScoreRequest r=new ScoreRequest(); r.setStudentId(1L); r.setCourseId(2L);
        r.setUsualScore(new BigDecimal("80")); r.setExamScore(new BigDecimal("90"));
        return r;
    }
    private void sourceRows(String semester) {
        Map<String,Object> student=new HashMap<>(); student.put("studentNo","0001"); student.put("studentName","测试学生"); student.put("className","测试班");
        Map<String,Object> course=new HashMap<>(); course.put("courseName","测试课程"); course.put("courseCode","CS1"); course.put("semester",semester);
        when(resources.detail("student",1L)).thenReturn(student); when(resources.detail("course",2L)).thenReturn(course);
    }
    @Test void calculatesWeightedTotalAndRoundsHalfUp() {
        assertEquals(new BigDecimal("87.00"),ScoreService.calculate(new BigDecimal("80"),new BigDecimal("90"),new BigDecimal("30")));
        assertEquals(new BigDecimal("60.01"),ScoreService.calculate(new BigDecimal("60.01"),new BigDecimal("60"),new BigDecimal("50")));
        assertEquals(new BigDecimal("0.00"),ScoreService.calculate(BigDecimal.ZERO,BigDecimal.ZERO,BigDecimal.ZERO));
        assertEquals(new BigDecimal("100.00"),ScoreService.calculate(new BigDecimal("100"),BigDecimal.ZERO,new BigDecimal("100")));
    }
    @Test void rejectsMissingOutOfRangeAndOverPrecisionScores() {
        BigDecimal[] invalid={null,new BigDecimal("-0.01"),new BigDecimal("100.01"),new BigDecimal("60.001")};
        for(BigDecimal value:invalid) {
            assertThrows(ServiceException.class,()->ScoreService.calculate(value,BigDecimal.ZERO,BigDecimal.ZERO));
            assertThrows(ServiceException.class,()->ScoreService.calculate(BigDecimal.ZERO,value,BigDecimal.ZERO));
            assertThrows(ServiceException.class,()->ScoreService.calculate(BigDecimal.ZERO,BigDecimal.ZERO,value));
        }
    }
    @Test void rejectsMissingIdsAndInvalidBatchSizesBeforeWriting() {
        assertThrows(ServiceException.class,()->service.save(null,new ScoreRequest()));
        assertThrows(ServiceException.class,()->service.batch(Collections.emptyList()));
        assertThrows(ServiceException.class,()->service.batch(Collections.nCopies(101,request())));
        verifyNoInteractions(jdbc,resources);
    }
    @Test void cannotRecordScoresForInaccessibleOrMissingSources() {
        when(resources.detail("student",1L)).thenThrow(new ServiceException("无权访问"));
        assertThrows(ServiceException.class,()->service.save(null,request()));
        verifyNoInteractions(jdbc);
    }
    @Test void requiresCourseSemesterBeforeWriting() {
        sourceRows(null);
        assertThrows(ServiceException.class,()->service.save(null,request()));
        verifyNoInteractions(jdbc);
    }
    @Test void handlesDuplicateStudentCourseWithUsefulMessage() {
        login(1L,"admin"); sourceRows("2026-2027-1");
        when(jdbc.update(any(PreparedStatementCreator.class),any(KeyHolder.class))).thenThrow(new DuplicateKeyException("duplicate"));
        ServiceException error=assertThrows(ServiceException.class,()->service.save(null,request()));
        assertTrue(error.getMessage().contains("已有成绩"));
    }
    @Test void cannotChangeStudentOfExistingScore() {
        login(2L,"teacher");
        Map<String,Object> existing=new HashMap<>(); existing.put("studentId",1L); existing.put("courseId",2L);
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(Collections.singletonList(existing));
        ScoreRequest r=request(); r.setStudentId(3L);
        assertThrows(ServiceException.class,()->service.save(10L,r));
        verifyNoInteractions(resources);
        verify(jdbc,never()).update(anyString(),any(Object[].class));
    }
    @Test void listKeepsOwnerScopeAndBindsAllSearchValues() {
        login(2L,"teacher");
        Map<String,Object> stats=new HashMap<>(); stats.put("total",0L);
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class)))
            .thenReturn(Collections.singletonList(stats),Collections.emptyList());
        service.list("x' OR 1=1 --",2L,"测试班","2026-2027-1","fail",1,10);
        ArgumentCaptor<String> sql=ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> args=ArgumentCaptor.forClass(Object[].class);
        verify(jdbc,times(2)).query(sql.capture(),args.capture(),any(RowMapper.class));
        assertTrue(sql.getAllValues().get(0).contains("CreateBy=?"));
        assertTrue(sql.getAllValues().get(0).contains("TotalScore<60"));
        assertFalse(sql.getAllValues().get(0).contains("OR 1=1"));
        assertEquals("teacher",args.getAllValues().get(0)[0]);
        assertTrue(Arrays.asList(args.getAllValues().get(0)).contains("x' OR 1=1 --"));
    }
}
