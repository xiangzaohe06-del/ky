package com.ruoyi;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.teach.domain.dto.bo.AttendanceRequest;
import com.ruoyi.teach.service.impl.AcademicResourceService;
import com.ruoyi.teach.service.impl.AttendanceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AttendanceServiceTests {
    private final JdbcTemplate jdbc=mock(JdbcTemplate.class);
    private final AcademicResourceService resources=mock(AcademicResourceService.class);
    private final AttendanceService service=new AttendanceService(jdbc,resources);
    @AfterEach void clearUser() { SecurityContextHolder.clearContext(); }
    private void login() {
        SysUser user=new SysUser(2L); user.setUserName("teacher");
        LoginUser principal=new LoginUser(2L,1L,user,Collections.emptySet());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal,null));
    }
    private AttendanceRequest valid() {
        AttendanceRequest request=new AttendanceRequest(); request.setCourseId(1L); request.setClassName("测试班"); request.setTitle("第1次课"); return request;
    }
    private Map<String,Object> map(Object... values) {
        Map<String,Object> result=new HashMap<>(); for(int i=0;i<values.length;i+=2) result.put((String)values[i],values[i+1]); return result;
    }
    private List<Map<String,Object>> row(Map<String,Object> value) { return Collections.singletonList(value); }
    @Test void validatesCourseClassTitleAndTimeWindows() {
        AttendanceService.validate(valid());
        AttendanceRequest r=valid(); r.setCourseId(null); assertThrows(ServiceException.class,()->AttendanceService.validate(r));
        r.setCourseId(1L); r.setClassName(" "); assertThrows(ServiceException.class,()->AttendanceService.validate(r));
        r.setClassName("测试班"); r.setTitle(""); assertThrows(ServiceException.class,()->AttendanceService.validate(r));
        r.setTitle("签到"); r.setDurationMinutes(121); assertThrows(ServiceException.class,()->AttendanceService.validate(r));
        r.setDurationMinutes(10); r.setLateAfterMinutes(11); assertThrows(ServiceException.class,()->AttendanceService.validate(r));
        r.setLateAfterMinutes(0); assertThrows(ServiceException.class,()->AttendanceService.validate(r));
        r.setLateAfterMinutes(10); AttendanceService.validate(r);
        verifyNoInteractions(jdbc,resources);
    }
    @Test void publicLookupRejectsMalformedCodesBeforeDatabaseAccess() {
        for(String code:Arrays.asList("","ABC","00000000","ABCDEFG'","ABCDEFGHI"))
            assertThrows(ServiceException.class,()->service.publicInfo(code));
        verifyNoInteractions(jdbc);
    }
    @Test void classListIsScopedToTeacherAndActiveStudents() {
        login(); service.classes();
        ArgumentCaptor<String> sql=ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> args=ArgumentCaptor.forClass(Object[].class);
        verify(jdbc).query(sql.capture(),args.capture(),any(RowMapper.class));
        assertTrue(sql.getValue().contains("CreateBy=?")); assertTrue(sql.getValue().contains("Status='在读'"));
        assertArrayEquals(new Object[]{"teacher"},args.getValue());
    }
    @Test void emptyRosterCannotCreateAttendanceTask() {
        login(); when(resources.detail("course",1L)).thenReturn(map("courseName","课程"));
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(Collections.emptyList());
        assertThrows(ServiceException.class,()->service.create(valid()));
        verify(jdbc,never()).batchUpdate(anyString(),anyList());
    }
    @Test void privateDetailsRejectInaccessibleTasksBeforeReadingRoster() {
        login(); when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(Collections.emptyList());
        assertThrows(ServiceException.class,()->service.detail(9L,"","",1,20));
        ArgumentCaptor<String> sql=ArgumentCaptor.forClass(String.class);
        verify(jdbc).query(sql.capture(),any(Object[].class),any(RowMapper.class));
        assertTrue(sql.getValue().contains("a.CreateBy=?"));
        assertFalse(sql.getValue().contains("teach_attendance_record"));
    }
    @Test void publicInfoHasNoStudentRosterOrTeacherAccountFields() {
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(row(map("title","签到","state","open")));
        service.publicInfo("abcd2345");
        ArgumentCaptor<String> sql=ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> args=ArgumentCaptor.forClass(Object[].class);
        verify(jdbc).query(sql.capture(),args.capture(),any(RowMapper.class));
        assertFalse(sql.getValue().contains("Student")); assertFalse(sql.getValue().contains("CreateBy"));
        assertArrayEquals(new Object[]{"ABCD2345"},args.getValue());
    }
    @Test void mismatchedStudentNameDoesNotWriteAttendance() {
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(
            row(map("id",1L,"state","open")),row(map("id",2L,"studentName","张三","status","pending")));
        assertThrows(ServiceException.class,()->service.checkin("ABCD2345","0001","李四"));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
    }
    @Test void repeatedSignedRequestReturnsOriginalReceiptEvenAfterClosing() {
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(
            row(map("id",1L,"state","closed")),row(map("id",2L,"studentName","张三","studentNo","0001","status","present","source","student","signedAt","2026-12-24 10:00:00")));
        Map<String,Object> receipt=service.checkin("ABCD2345","0001","张三");
        assertEquals("present",receipt.get("status")); assertEquals(4,receipt.size()); assertFalse(receipt.containsKey("id"));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
    }
    @Test void closedAndCancelledTasksRejectNewSubmissions() {
        for(String state:Arrays.asList("closed","cancelled")) {
            reset(jdbc);
            when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(
                row(map("id",1L,"state",state)),row(map("id",2L,"studentName","张三","status","pending")));
            assertThrows(ServiceException.class,()->service.checkin("ABCD2345","0001","张三"));
            verify(jdbc,never()).update(anyString(),any(Object[].class));
        }
    }
    @Test void studentCannotOverrideTeacherRegisteredLeave() {
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(
            row(map("id",1L,"state","open")),row(map("id",2L,"studentName","张三","status","leave","source","teacher")));
        assertThrows(ServiceException.class,()->service.checkin("ABCD2345","0001","张三"));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
    }
    @Test void checkinUsesServerLateFlagForClassification() {
        for(Object late:Arrays.asList(Boolean.FALSE,Boolean.TRUE,0,1)) {
            reset(jdbc); boolean isLate=Boolean.TRUE.equals(late) || Integer.valueOf(1).equals(late);
            String expected=isLate?"late":"present";
            when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(
                row(map("id",1L,"state","open","isLate",late)),row(map("id",2L,"studentName","张三","status","pending")),
                row(map("studentName","张三","studentNo","0001","status",expected,"signedAt","2026-12-24 10:00:00")));
            assertEquals(expected,service.checkin("ABCD2345","0001","张三").get("status"));
            verify(jdbc).update(anyString(),eq(expected),eq(2L));
        }
    }
    @Test void teacherCorrectionRequiresReasonAndCreatesAudit() {
        login(); assertThrows(ServiceException.class,()->service.correct(1L,2L,"leave"," "));
        when(jdbc.query(anyString(),any(Object[].class),any(RowMapper.class))).thenReturn(row(map("id",1L,"state","closed")),row(map("id",2L,"status","absent")));
        service.correct(1L,2L,"leave","病假");
        verify(jdbc).update(startsWith("INSERT INTO teach_attendance_audit"),eq(2L),eq("absent"),eq("leave"),eq("病假"),eq("teacher"));
    }
}
