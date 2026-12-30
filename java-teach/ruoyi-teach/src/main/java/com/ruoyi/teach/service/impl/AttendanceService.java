package com.ruoyi.teach.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.teach.domain.dto.bo.AttendanceRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.sql.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final JdbcTemplate jdbc;
    private final AcademicResourceService resources;
    private static final SecureRandom RANDOM=new SecureRandom();
    private static final String ALPHABET="23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String STATE="CASE WHEN a.Status='CANCELLED' THEN 'cancelled' WHEN a.Status='CLOSED' OR a.EndsAt<=NOW() THEN 'closed' ELSE 'open' END";
    private static final String EFFECTIVE="CASE WHEN r.Status='pending' AND a.Status<>'CANCELLED' AND (a.Status='CLOSED' OR a.EndsAt<=NOW()) THEN 'absent' ELSE r.Status END";
    private static final String SESSION_COLUMNS="a.Id AS id,a.CourseId AS courseId,a.CourseName AS courseName,a.CourseCode AS courseCode,"+
        "a.Semester AS semester,a.ClassName AS className,a.Title AS title,a.JoinCode AS joinCode,a.StartedAt AS startedAt,a.LateAt AS lateAt,"+
        "a.EndsAt AS endsAt,a.CreateBy AS createBy,"+STATE+" AS state,GREATEST(0,TIMESTAMPDIFF(SECOND,NOW(),a.EndsAt)) AS remainingSeconds";
    private String scope(String alias,List<Object> args) {
        if(SecurityUtils.isAdmin(SecurityUtils.getUserId())) return "";
        args.add(SecurityUtils.getUsername()); return " AND "+alias+"CreateBy=?";
    }
    private List<Map<String,Object>> query(String sql,List<Object> args) {
        return jdbc.query(sql,args.toArray(),(rs,index)->{
            Map<String,Object> row=new LinkedHashMap<>(); ResultSetMetaData meta=rs.getMetaData();
            for(int i=1;i<=meta.getColumnCount();i++) {
                Object value=rs.getObject(i);
                if(value instanceof java.util.Date) value=rs.getString(i).replaceAll("\\.0$","");
                row.put(meta.getColumnLabel(i),value);
            }
            return row;
        });
    }
    private static String text(String value,int max,String label,boolean required) {
        String result=value==null?"":value.trim();
        if(required && result.isEmpty()) throw new ServiceException("请填写"+label);
        if(result.length()>max) throw new ServiceException(label+"内容过长");
        return result;
    }
    public static void validate(AttendanceRequest request) {
        if(request==null || request.getCourseId()==null || request.getCourseId()<=0) throw new ServiceException("请选择课程");
        text(request.getClassName(),100,"班级",true); text(request.getTitle(),100,"签到标题",true);
        if(request.getDurationMinutes()==null || request.getDurationMinutes()<1 || request.getDurationMinutes()>120)
            throw new ServiceException("签到时长须为1至120分钟");
        if(request.getLateAfterMinutes()==null || request.getLateAfterMinutes()<1 || request.getLateAfterMinutes()>request.getDurationMinutes())
            throw new ServiceException("迟到时间须为1分钟至签到总时长；与总时长相同表示不区分迟到");
    }
    public List<Map<String,Object>> classes() {
        List<Object> args=new ArrayList<>();
        return query("SELECT ClassName AS className,COUNT(*) AS students FROM teach_student WHERE DeleteTime IS NULL AND Status='在读'"+
            scope("",args)+" GROUP BY ClassName ORDER BY ClassName",args);
    }
    @Transactional
    public Map<String,Object> create(AttendanceRequest request) {
        validate(request);
        Map<String,Object> course=resources.detail("course",request.getCourseId());
        List<Object> args=new ArrayList<>(); args.add(request.getClassName().trim());
        List<Map<String,Object>> roster=query("SELECT Id AS id,StudentNo AS studentNo,StudentName AS studentName,ClassName AS className"+
            " FROM teach_student WHERE ClassName=? AND DeleteTime IS NULL AND Status='在读'"+scope("",args)+" ORDER BY StudentNo LIMIT 1001",args);
        if(roster.isEmpty()) throw new ServiceException("该班暂无可访问的在读学生，请先完善学生管理");
        if(roster.size()>1000) throw new ServiceException("单次签到最多1000名学生，请拆分班级");
        long id=0;
        for(int attempt=0;attempt<5;attempt++) {
            StringBuilder code=new StringBuilder();
            for(int i=0;i<8;i++) code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
            List<Object> values=Arrays.asList(request.getCourseId(),course.get("courseName"),course.get("courseCode"),
                course.get("semester")==null?"":course.get("semester"),request.getClassName().trim(),request.getTitle().trim(),code.toString(),
                request.getLateAfterMinutes(),request.getDurationMinutes(),SecurityUtils.getUsername());
            GeneratedKeyHolder key=new GeneratedKeyHolder();
            try {
                jdbc.update(connection->{
                    PreparedStatement statement=connection.prepareStatement("INSERT INTO teach_attendance_session "+
                        "(CourseId,CourseName,CourseCode,Semester,ClassName,Title,JoinCode,StartedAt,LateAt,EndsAt,CreateBy)"+
                        " VALUES (?,?,?,?,?,?,?,NOW(),TIMESTAMPADD(MINUTE,?,NOW()),TIMESTAMPADD(MINUTE,?,NOW()),?)",Statement.RETURN_GENERATED_KEYS);
                    for(int i=0;i<values.size();i++) statement.setObject(i+1,values.get(i));
                    return statement;
                },key);
                id=Objects.requireNonNull(key.getKey()).longValue(); break;
            } catch(DuplicateKeyException e) { if(attempt==4) throw new ServiceException("生成签到码失败，请重试"); }
        }
        List<Object[]> inserts=new ArrayList<>();
        for(Map<String,Object> student:roster) inserts.add(new Object[]{id,student.get("id"),student.get("studentNo"),student.get("studentName"),student.get("className")});
        jdbc.batchUpdate("INSERT INTO teach_attendance_record (SessionId,StudentId,StudentNo,StudentName,ClassName) VALUES (?,?,?,?,?)",inserts);
        return session(id,false);
    }
    public Map<String,Object> list(String keyword,String state,int pageNum,int pageSize) {
        checkPage(pageNum,pageSize); keyword=text(keyword,200,"关键词",false);
        if(state!=null && !state.isEmpty() && !Arrays.asList("open","closed","cancelled").contains(state)) throw new ServiceException("签到状态无效");
        List<Object> args=new ArrayList<>(); String where=" WHERE 1=1"+scope("a.",args);
        if(!keyword.isEmpty()) {
            where+=" AND (INSTR(a.Title,?)>0 OR INSTR(a.CourseName,?)>0 OR INSTR(a.ClassName,?)>0)";
            args.add(keyword); args.add(keyword); args.add(keyword);
        }
        if(state!=null && !state.isEmpty()) { where+=" AND ("+STATE+")=?"; args.add(state); }
        Long total=jdbc.queryForObject("SELECT COUNT(*) FROM teach_attendance_session a"+where,args.toArray(),Long.class);
        args.add(pageSize); args.add((pageNum-1)*pageSize);
        List<Map<String,Object>> rows=query("SELECT "+SESSION_COLUMNS+",(SELECT COUNT(*) FROM teach_attendance_record r WHERE r.SessionId=a.Id) AS expectedCount,"+
            "(SELECT COUNT(*) FROM teach_attendance_record r WHERE r.SessionId=a.Id AND r.Status IN ('present','late')) AS attendedCount"+
            " FROM teach_attendance_session a"+where+" ORDER BY a.Id DESC LIMIT ? OFFSET ?",args);
        Map<String,Object> result=new LinkedHashMap<>(); result.put("data",rows); result.put("total",total); return result;
    }
    private void checkPage(int pageNum,int pageSize) {
        if(pageNum<1 || pageNum>100000 || pageSize<1 || pageSize>100) throw new ServiceException("分页参数无效");
    }
    private Map<String,Object> session(long id,boolean lock) {
        List<Object> args=new ArrayList<>(); args.add(id);
        List<Map<String,Object>> rows=query("SELECT "+SESSION_COLUMNS+" FROM teach_attendance_session a WHERE a.Id=?"+scope("a.",args)+(lock?" FOR UPDATE":""),args);
        if(rows.isEmpty()) throw new ServiceException("签到任务不存在或无权访问");
        return rows.get(0);
    }
    public Map<String,Object> detail(long id,String keyword,String recordStatus,int pageNum,int pageSize) {
        checkPage(pageNum,pageSize); Map<String,Object> task=session(id,false);
        keyword=text(keyword,100,"关键词",false);
        if(recordStatus!=null && !recordStatus.isEmpty() && !Arrays.asList("pending","present","late","leave","absent").contains(recordStatus))
            throw new ServiceException("出勤状态无效");
        String base=" FROM teach_attendance_record r JOIN teach_attendance_session a ON a.Id=r.SessionId WHERE a.Id=?";
        Map<String,Object> stats=query("SELECT COUNT(*) AS expected,COALESCE(SUM(t.status='present'),0) AS present,"+
            "COALESCE(SUM(t.status='late'),0) AS late,COALESCE(SUM(t.status='leave'),0) AS onLeave,"+
            "COALESCE(SUM(t.status='absent'),0) AS absent,COALESCE(SUM(t.status='pending'),0) AS pending FROM "+
            "(SELECT "+EFFECTIVE+" AS status"+base+") t",Collections.singletonList(id)).get(0);
        List<Object> args=new ArrayList<>(); args.add(id);
        String filters="";
        if(!keyword.isEmpty()) { filters+=" AND (INSTR(r.StudentNo,?)>0 OR INSTR(r.StudentName,?)>0)"; args.add(keyword); args.add(keyword); }
        if(recordStatus!=null && !recordStatus.isEmpty()) { filters+=" AND ("+EFFECTIVE+")=?"; args.add(recordStatus); }
        Long total=jdbc.queryForObject("SELECT COUNT(*)"+base+filters,args.toArray(),Long.class);
        args.add(pageSize); args.add((pageNum-1)*pageSize);
        List<Map<String,Object>> records=query("SELECT r.Id AS id,r.StudentNo AS studentNo,r.StudentName AS studentName,r.ClassName AS className,"+
            EFFECTIVE+" AS status,r.SignedAt AS signedAt,r.Source AS source,r.Remark AS remark,r.UpdatedAt AS updatedAt"+base+filters+" ORDER BY r.StudentNo LIMIT ? OFFSET ?",args);
        Map<String,Object> result=new LinkedHashMap<>(); result.put("session",task); result.put("statistics",stats); result.put("data",records); result.put("total",total); return result;
    }
    @Transactional
    public void end(long id,boolean cancel) {
        Map<String,Object> task=session(id,true);
        if("cancelled".equals(task.get("state"))) throw new ServiceException("签到已取消");
        if(!cancel && "closed".equals(task.get("state"))) return;
        jdbc.update("UPDATE teach_attendance_session SET Status=?,ClosedAt=NOW() WHERE Id=?",cancel?"CANCELLED":"CLOSED",id);
    }
    @Transactional
    public void correct(long sessionId,long recordId,String status,String remark) {
        if(!Arrays.asList("present","late","leave","absent").contains(status)) throw new ServiceException("出勤状态无效");
        remark=text(remark,500,"更正说明",true);
        Map<String,Object> task=session(sessionId,true);
        if("cancelled".equals(task.get("state"))) throw new ServiceException("已取消的签到不能更正");
        List<Map<String,Object>> rows=query("SELECT r.Id AS id,"+EFFECTIVE+" AS status FROM teach_attendance_record r"+
            " JOIN teach_attendance_session a ON a.Id=r.SessionId WHERE r.SessionId=? AND r.Id=? FOR UPDATE",Arrays.asList(sessionId,recordId));
        if(rows.isEmpty()) throw new ServiceException("该学生不在本次签到名单中");
        jdbc.update("INSERT INTO teach_attendance_audit (RecordId,OldStatus,NewStatus,Remark,Operator) VALUES (?,?,?,?,?)",
            recordId,rows.get(0).get("status"),status,remark,SecurityUtils.getUsername());
        jdbc.update("UPDATE teach_attendance_record SET Status=?,Source='teacher',Remark=?,UpdatedBy=?,UpdatedAt=NOW() WHERE Id=?",
            status,remark,SecurityUtils.getUsername(),recordId);
    }
    private static String checkCode(String code) {
        String value=text(code,8,"签到码",true).toUpperCase(Locale.ROOT);
        if(!value.matches("[23456789ABCDEFGHJKLMNPQRSTUVWXYZ]{8}")) throw new ServiceException("签到码格式无效");
        return value;
    }
    public Map<String,Object> publicInfo(String code) {
        code=checkCode(code);
        List<Map<String,Object>> rows=query("SELECT a.Title AS title,a.CourseName AS courseName,a.ClassName AS className,a.Semester AS semester,"+
            "a.StartedAt AS startedAt,a.LateAt AS lateAt,a.EndsAt AS endsAt,"+STATE+" AS state,"+
            "GREATEST(0,TIMESTAMPDIFF(SECOND,NOW(),a.EndsAt)) AS remainingSeconds FROM teach_attendance_session a WHERE a.JoinCode=?",Collections.singletonList(code));
        if(rows.isEmpty()) throw new ServiceException("签到码不存在，请向老师确认");
        return rows.get(0);
    }
    @Transactional
    public Map<String,Object> checkin(String code,String studentNo,String studentName) {
        code=checkCode(code); studentNo=text(studentNo,32,"学号",true); studentName=text(studentName,64,"姓名",true);
        List<Map<String,Object>> tasks=query("SELECT a.Id AS id,"+STATE+" AS state,(NOW()>a.LateAt) AS isLate"+
            " FROM teach_attendance_session a WHERE a.JoinCode=? FOR UPDATE",Collections.singletonList(code));
        if(tasks.isEmpty()) throw new ServiceException("签到码不存在，请向老师确认");
        Map<String,Object> task=tasks.get(0);
        List<Map<String,Object>> rows=query("SELECT Id AS id,StudentNo AS studentNo,StudentName AS studentName,Status AS status,"+
            "SignedAt AS signedAt,Source AS source FROM teach_attendance_record WHERE SessionId=? AND StudentNo=? FOR UPDATE",Arrays.asList(task.get("id"),studentNo));
        if(rows.isEmpty() || !studentName.equals(rows.get(0).get("studentName")))
            throw new ServiceException("学号或姓名不匹配，或不在本次签到名单中");
        if("cancelled".equals(task.get("state"))) throw new ServiceException("本次签到已取消");
        Map<String,Object> record=rows.get(0);
        if(record.get("signedAt")!=null && "student".equals(record.get("source"))) return receipt(record);
        if(!"pending".equals(record.get("status"))) throw new ServiceException("老师已登记你的出勤状态，请联系老师核对");
        if(!"open".equals(task.get("state"))) throw new ServiceException("本次签到已结束，请联系老师登记");
        Object late=task.get("isLate");
        boolean isLate=Boolean.TRUE.equals(late) || (late instanceof Number && ((Number)late).intValue()!=0);
        jdbc.update("UPDATE teach_attendance_record SET Status=?,SignedAt=NOW(),Source='student',UpdatedAt=NOW() WHERE Id=?",
            isLate?"late":"present",record.get("id"));
        Map<String,Object> saved=query("SELECT StudentNo AS studentNo,StudentName AS studentName,Status AS status,SignedAt AS signedAt FROM teach_attendance_record WHERE Id=?",
            Collections.singletonList(record.get("id"))).get(0);
        return receipt(saved);
    }
    private Map<String,Object> receipt(Map<String,Object> record) {
        Map<String,Object> result=new LinkedHashMap<>();
        for(String key:Arrays.asList("studentNo","studentName","status","signedAt")) result.put(key,record.get(key));
        return result;
    }
}
