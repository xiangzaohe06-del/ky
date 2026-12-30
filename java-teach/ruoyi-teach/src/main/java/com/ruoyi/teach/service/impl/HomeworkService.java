package com.ruoyi.teach.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.teach.domain.dto.bo.HomeworkRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class HomeworkService {
    private final JdbcTemplate jdbc;
    private final AcademicResourceService resources;
    private final HomeworkFiles files;
    private final ObjectMapper mapper;
    private static final SecureRandom RANDOM=new SecureRandom();
    private static final String ALPHABET="23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String STATE="CASE WHEN t.Status='CANCELLED' THEN 'cancelled' WHEN t.Status='CLOSED' THEN 'closed' WHEN NOW()<=t.DueAt THEN 'open' WHEN t.AllowLate=1 THEN 'late' ELSE 'closed' END";
    private static final String TASK="t.Id AS id,t.CourseId AS courseId,t.CourseName AS courseName,t.CourseCode AS courseCode,t.Semester AS semester,"+
        "t.ClassName AS className,t.Title AS title,t.Description AS description,t.JoinCode AS joinCode,t.DueAt AS dueAt,t.AllowLate AS allowLate,t.MaxScore AS maxScore,"+
        "t.AttachmentIds AS attachmentIds,t.CreateBy AS createBy,t.CreateTime AS createTime,"+STATE+" AS state,(NOW()>t.DueAt) AS overdue";
    private static final String WORK="r.Id AS id,r.TaskId AS taskId,r.StudentId AS studentId,r.StudentNo AS studentNo,r.StudentName AS studentName,r.ClassName AS className,"+
        "r.State AS state,r.Content AS content,r.AttachmentIds AS attachmentIds,r.Version AS version,r.SubmittedAt AS submittedAt,r.IsLate AS isLate,r.Score AS score,"+
        "r.Feedback AS feedback,r.ReviewedAt AS reviewedAt,r.ReturnUntil AS returnUntil,r.ReturnReason AS returnReason,r.ReceiptToken AS receiptToken,(r.ReturnUntil>=NOW()) AS canRevise";
    private List<Map<String,Object>> query(String sql,List<Object> args) {
        return jdbc.query(sql,args.toArray(),(rs,index)->{
            Map<String,Object> row=new LinkedHashMap<>(); ResultSetMetaData meta=rs.getMetaData();
            for(int i=1;i<=meta.getColumnCount();i++) {
                Object value=rs.getObject(i);
                if(value instanceof java.util.Date || value instanceof LocalDateTime) value=rs.getString(i).replaceAll("\\.0$","");
                row.put(meta.getColumnLabel(i),value);
            }
            return row;
        });
    }
    private String scope(List<Object> args) {
        if(SecurityUtils.isAdmin(SecurityUtils.getUserId())) return "";
        args.add(SecurityUtils.getUsername()); return " AND t.CreateBy=?";
    }
    private String json(List<String> ids) { try { return mapper.writeValueAsString(ids); } catch(Exception e) { throw new ServiceException("附件信息无效"); } }
    private List<String> ids(Object value) {
        if(value==null || String.valueOf(value).isEmpty()) return Collections.emptyList();
        try { return HomeworkRules.ids(mapper.readValue(String.valueOf(value),new TypeReference<List<String>>(){})); }
        catch(Exception e) { throw new ServiceException("附件信息无效"); }
    }
    private void page(int number,int size) { if(number<1 || number>100000 || size<1 || size>100) throw new ServiceException("分页参数无效"); }
    private Map<String,Object> task(long id,boolean teacher,boolean lock) {
        List<Object> args=new ArrayList<>(); args.add(id);
        List<Map<String,Object>> rows=query("SELECT "+TASK+" FROM teach_homework t WHERE t.Id=?"+(teacher?scope(args):"")+(lock?" FOR UPDATE":""),args);
        if(rows.isEmpty()) throw new ServiceException("作业不存在或无权访问"); return rows.get(0);
    }
    private Map<String,Object> record(long taskId,long id,boolean lock) {
        List<Map<String,Object>> rows=query("SELECT "+WORK+" FROM teach_homework_submission r WHERE r.TaskId=? AND r.Id=?"+(lock?" FOR UPDATE":""),Arrays.asList(taskId,id));
        if(rows.isEmpty()) throw new ServiceException("该学生不在作业名单中"); return rows.get(0);
    }
    private Map<String,Object> taskView(Map<String,Object> task,boolean teacher) {
        Map<String,Object> result=new LinkedHashMap<>();
        List<String> keys=teacher?Arrays.asList("id","courseId","courseName","courseCode","semester","className","title","description","joinCode","dueAt","allowLate","maxScore","createBy","createTime","state","overdue"):
            Arrays.asList("courseName","semester","className","title","description","dueAt","allowLate","maxScore","state","overdue");
        for(String key:keys) result.put(key,task.get(key));
        result.put("attachments",files.metadata(ids(task.get("attachmentIds")))); return result;
    }
    private Map<String,Object> workView(Map<String,Object> record) {
        Map<String,Object> result=new LinkedHashMap<>(record); result.remove("receiptToken"); result.remove("attachmentIds");
        result.put("attachments",files.metadata(ids(record.get("attachmentIds")))); return result;
    }
    private long insertTask(HomeworkRequest request,Map<String,Object> course) {
        for(int attempt=0;attempt<5;attempt++) {
            StringBuilder code=new StringBuilder(); for(int i=0;i<8;i++) code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
            List<Object> values=Arrays.asList(request.getCourseId(),course.get("courseName"),course.get("courseCode"),course.get("semester")==null?"":course.get("semester"),
                request.getClassName().trim(),request.getTitle().trim(),request.getDescription().trim(),code.toString(),Timestamp.valueOf(HomeworkRules.dateTime(request.getDueAt())),
                Boolean.TRUE.equals(request.getAllowLate())?1:0,request.getMaxScore(),json(HomeworkRules.ids(request.getAttachments())),SecurityUtils.getUsername());
            GeneratedKeyHolder key=new GeneratedKeyHolder();
            try {
                jdbc.update(connection->{ PreparedStatement statement=connection.prepareStatement("INSERT INTO teach_homework "+
                    "(CourseId,CourseName,CourseCode,Semester,ClassName,Title,Description,JoinCode,DueAt,AllowLate,MaxScore,AttachmentIds,CreateBy) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS);
                    for(int i=0;i<values.size();i++) statement.setObject(i+1,values.get(i)); return statement;
                },key);
                return Objects.requireNonNull(key.getKey()).longValue();
            } catch(DuplicateKeyException e) { if(attempt==4) throw new ServiceException("生成作业码失败，请重试"); }
        }
        throw new ServiceException("发布失败");
    }
    private void future(String date) {
        Long seconds=jdbc.queryForObject("SELECT TIMESTAMPDIFF(SECOND,NOW(),?)",new Object[]{Timestamp.valueOf(HomeworkRules.dateTime(date))},Long.class);
        if(seconds==null || seconds<=0 || seconds>366L*24*3600) throw new ServiceException("截止时间须晚于当前时间，且在一年以内");
    }
    @Transactional
    public Map<String,Object> create(HomeworkRequest request) {
        HomeworkRules.validate(request); future(request.getDueAt());
        Map<String,Object> course=resources.detail("course",request.getCourseId());
        List<Object> args=new ArrayList<>(); args.add(request.getClassName().trim());
        String owner=""; if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) { owner=" AND CreateBy=?"; args.add(SecurityUtils.getUsername()); }
        List<Map<String,Object>> students=query("SELECT Id AS id,StudentNo AS studentNo,StudentName AS studentName,ClassName AS className FROM teach_student"+
            " WHERE ClassName=? AND Status='在读' AND DeleteTime IS NULL"+owner+" ORDER BY StudentNo LIMIT 1001",args);
        if(students.isEmpty() || students.size()>1000) throw new ServiceException("该班须有1至1000名可访问的在读学生");
        List<String> attachments=HomeworkRules.ids(request.getAttachments()); files.validateTeacher(attachments,null);
        long id=insertTask(request,course); files.bind(attachments,id);
        List<Object[]> roster=new ArrayList<>();
        for(Map<String,Object> student:students) roster.add(new Object[]{id,student.get("id"),student.get("studentNo"),student.get("studentName"),student.get("className")});
        jdbc.batchUpdate("INSERT INTO teach_homework_submission (TaskId,StudentId,StudentNo,StudentName,ClassName) VALUES (?,?,?,?,?)",roster);
        return taskView(task(id,true,false),true);
    }
    @Transactional
    public void update(long id,HomeworkRequest request) {
        HomeworkRules.validate(request); Map<String,Object> task=task(id,true,true);
        if("cancelled".equals(task.get("state"))) throw new ServiceException("已取消作业不能编辑");
        if(((Number)task.get("courseId")).longValue()!=request.getCourseId() || !String.valueOf(task.get("className")).equals(request.getClassName().trim()) ||
            new BigDecimal(String.valueOf(task.get("maxScore"))).compareTo(request.getMaxScore())!=0) throw new ServiceException("发布后不能更换课程、班级或满分");
        if(!HomeworkRules.dateTime(String.valueOf(task.get("dueAt"))).equals(HomeworkRules.dateTime(request.getDueAt()))) future(request.getDueAt());
        List<String> attachments=HomeworkRules.ids(request.getAttachments()); files.validateTeacher(attachments,id); files.bind(attachments,id);
        jdbc.update("UPDATE teach_homework SET Title=?,Description=?,DueAt=?,AllowLate=?,AttachmentIds=?,UpdateTime=NOW() WHERE Id=?",
            request.getTitle().trim(),request.getDescription().trim(),Timestamp.valueOf(HomeworkRules.dateTime(request.getDueAt())),Boolean.TRUE.equals(request.getAllowLate())?1:0,json(attachments),id);
    }
    public Map<String,Object> list(String keyword,String state,int pageNum,int pageSize) {
        page(pageNum,pageSize); keyword=HomeworkRules.text(keyword,200,"关键词",false);
        if(state!=null && !state.isEmpty() && !Arrays.asList("open","late","closed","cancelled").contains(state)) throw new ServiceException("作业状态无效");
        List<Object> args=new ArrayList<>(); String where=" WHERE 1=1"+scope(args);
        if(!keyword.isEmpty()) { where+=" AND (INSTR(t.Title,?)>0 OR INSTR(t.CourseName,?)>0 OR INSTR(t.ClassName,?)>0)"; args.add(keyword); args.add(keyword); args.add(keyword); }
        if(state!=null && !state.isEmpty()) { where+=" AND ("+STATE+")=?"; args.add(state); }
        Long total=jdbc.queryForObject("SELECT COUNT(*) FROM teach_homework t"+where,args.toArray(),Long.class);
        args.add(pageSize); args.add((pageNum-1)*pageSize);
        List<Map<String,Object>> rows=query("SELECT t.Id AS id,t.Title AS title,t.CourseName AS courseName,t.ClassName AS className,t.DueAt AS dueAt,"+STATE+" AS state,"+
            "(SELECT COUNT(*) FROM teach_homework_submission r WHERE r.TaskId=t.Id) AS expected,"+
            "(SELECT COUNT(*) FROM teach_homework_submission r WHERE r.TaskId=t.Id AND r.SubmittedAt IS NOT NULL) AS submitted,"+
            "(SELECT COUNT(*) FROM teach_homework_submission r WHERE r.TaskId=t.Id AND r.State='reviewed') AS reviewed FROM teach_homework t"+where+" ORDER BY t.Id DESC LIMIT ? OFFSET ?",args);
        Map<String,Object> result=new LinkedHashMap<>(); result.put("data",rows); result.put("total",total); return result;
    }
    public Map<String,Object> detail(long id,String keyword,String workState,int pageNum,int pageSize) {
        page(pageNum,pageSize); Map<String,Object> task=task(id,true,false); keyword=HomeworkRules.text(keyword,100,"关键词",false);
        if(workState!=null && !workState.isEmpty() && !Arrays.asList("pending","submitted","reviewed","returned").contains(workState)) throw new ServiceException("提交状态无效");
        Map<String,Object> stats=query("SELECT COUNT(*) AS expected,COALESCE(SUM(SubmittedAt IS NOT NULL),0) AS submitted,COALESCE(SUM(State='pending'),0) AS pending,"+
            "COALESCE(SUM(State='reviewed'),0) AS reviewed,COALESCE(SUM(State='returned'),0) AS returned,COALESCE(SUM(IsLate=1),0) AS late FROM teach_homework_submission WHERE TaskId=?",Collections.singletonList(id)).get(0);
        List<Object> args=new ArrayList<>(); args.add(id); String where=" WHERE r.TaskId=?";
        if(!keyword.isEmpty()) { where+=" AND (INSTR(r.StudentNo,?)>0 OR INSTR(r.StudentName,?)>0)"; args.add(keyword); args.add(keyword); }
        if(workState!=null && !workState.isEmpty()) { where+=" AND r.State=?"; args.add(workState); }
        Long total=jdbc.queryForObject("SELECT COUNT(*) FROM teach_homework_submission r"+where,args.toArray(),Long.class);
        args.add(pageSize); args.add((pageNum-1)*pageSize);
        List<Map<String,Object>> rows=query("SELECT r.Id AS id,r.StudentNo AS studentNo,r.StudentName AS studentName,r.ClassName AS className,r.State AS state,"+
            "r.Version AS version,r.SubmittedAt AS submittedAt,r.IsLate AS isLate,r.Score AS score FROM teach_homework_submission r"+where+" ORDER BY r.StudentNo LIMIT ? OFFSET ?",args);
        Map<String,Object> result=new LinkedHashMap<>(); result.put("task",taskView(task,true)); result.put("statistics",stats); result.put("data",rows); result.put("total",total); return result;
    }
    public Map<String,Object> teacherWork(long id,long recordId) {
        task(id,true,false); Map<String,Object> result=workView(record(id,recordId,false));
        List<Map<String,Object>> versions=query("SELECT Version AS version,Content AS content,AttachmentIds AS attachmentIds,IsLate AS isLate,SubmittedAt AS submittedAt"+
            " FROM teach_homework_version WHERE SubmissionId=? ORDER BY Version DESC",Collections.singletonList(recordId));
        for(Map<String,Object> version:versions) { version.put("attachments",files.metadata(ids(version.remove("attachmentIds")))); }
        result.put("versions",versions);
        result.put("reviews",query("SELECT Version AS version,Action AS action,Score AS score,Feedback AS feedback,Operator AS operator,CreateTime AS createTime FROM teach_homework_review WHERE SubmissionId=? ORDER BY Id DESC",Collections.singletonList(recordId)));
        return result;
    }
    private void audit(long id,int version,String action,BigDecimal score,String feedback) {
        jdbc.update("INSERT INTO teach_homework_review (SubmissionId,Version,Action,Score,Feedback,Operator) VALUES (?,?,?,?,?,?)",id,version,action,score,feedback,SecurityUtils.getUsername());
    }
    @Transactional
    public void review(long id,long recordId,int version,BigDecimal score,String feedback) {
        Map<String,Object> task=task(id,true,true),record=record(id,recordId,true);
        if("cancelled".equals(task.get("state"))) throw new ServiceException("已取消作业不能批改");
        if(!Arrays.asList("submitted","reviewed").contains(record.get("state"))) throw new ServiceException("该作业尚未提交，或正在退回修改中");
        if(version!=((Number)record.get("version")).intValue()) throw new ServiceException("学生已更新作业，请刷新后批改");
        HomeworkRules.score(score,new BigDecimal(String.valueOf(task.get("maxScore")))); feedback=HomeworkRules.text(feedback,2000,"评语",false);
        jdbc.update("UPDATE teach_homework_submission SET State='reviewed',Score=?,Feedback=?,ReviewedAt=NOW(),ReturnUntil=NULL,ReturnReason=NULL WHERE Id=?",score,feedback,recordId);
        audit(recordId,version,"grade",score,feedback);
    }
    @Transactional
    public void returnWork(long id,long recordId,int version,int hours,String reason) {
        reason=HomeworkRules.text(reason,2000,"退回原因",true); if(hours<1 || hours>168) throw new ServiceException("修改时限须为1至168小时");
        Map<String,Object> task=task(id,true,true),record=record(id,recordId,true);
        if("cancelled".equals(task.get("state")) || record.get("submittedAt")==null) throw new ServiceException("该作业不能退回");
        if(version!=((Number)record.get("version")).intValue()) throw new ServiceException("学生已更新作业，请刷新后操作");
        jdbc.update("UPDATE teach_homework_submission SET State='returned',Score=NULL,Feedback=NULL,ReviewedAt=NULL,ReturnUntil=TIMESTAMPADD(HOUR,?,NOW()),ReturnReason=? WHERE Id=?",hours,reason,recordId);
        audit(recordId,version,"return",null,reason);
    }
    @Transactional
    public void resetAccess(long id,long recordId,String reason) {
        reason=HomeworkRules.text(reason,2000,"重置原因",true); task(id,true,true); Map<String,Object> record=record(id,recordId,true);
        jdbc.update("UPDATE teach_homework_submission SET ReceiptToken=NULL WHERE Id=?",recordId);
        audit(recordId,((Number)record.get("version")).intValue(),"reset_access",null,reason);
    }
    @Transactional
    public void changeState(long id,String action) {
        Map<String,Object> task=task(id,true,true);
        if(!Arrays.asList("close","reopen","cancel").contains(action)) throw new ServiceException("作业操作无效");
        if("cancelled".equals(task.get("state"))) throw new ServiceException("该作业已取消");
        if("reopen".equals(action) && HomeworkRules.truth(task.get("overdue")) && !HomeworkRules.truth(task.get("allowLate"))) throw new ServiceException("请先延长截止时间或允许补交");
        jdbc.update("UPDATE teach_homework SET Status=?,UpdateTime=NOW() WHERE Id=?","cancel".equals(action)?"CANCELLED":"reopen".equals(action)?"OPEN":"CLOSED",id);
    }
    private String code(String input) {
        String result=HomeworkRules.text(input,8,"作业码",true).toUpperCase(Locale.ROOT);
        if(!result.matches("[23456789ABCDEFGHJKLMNPQRSTUVWXYZ]{8}")) throw new ServiceException("作业码格式无效"); return result;
    }
    public Map<String,Object> publicInfo(String input) {
        List<Map<String,Object>> rows=query("SELECT "+TASK+" FROM teach_homework t WHERE t.JoinCode=?",Collections.singletonList(code(input)));
        if(rows.isEmpty()) throw new ServiceException("作业码不存在，请向老师确认");
        Map<String,Object> view=taskView(rows.get(0),false); view.remove("attachments"); return view;
    }
    private String newToken() {
        byte[] bytes=new byte[32]; RANDOM.nextBytes(bytes); StringBuilder token=new StringBuilder();
        for(byte b:bytes) token.append(String.format("%02x",b&255)); return token.toString();
    }
    @Transactional
    public Map<String,Object> access(String input,String studentNo,String studentName,String token) {
        studentNo=HomeworkRules.text(studentNo,32,"学号",true); studentName=HomeworkRules.text(studentName,64,"姓名",true);
        List<Map<String,Object>> tasks=query("SELECT "+TASK+" FROM teach_homework t WHERE t.JoinCode=? FOR UPDATE",Collections.singletonList(code(input)));
        if(tasks.isEmpty()) throw new ServiceException("作业码不存在，请向老师确认"); Map<String,Object> task=tasks.get(0);
        List<Map<String,Object>> rows=query("SELECT "+WORK+" FROM teach_homework_submission r WHERE r.TaskId=? AND r.StudentNo=? FOR UPDATE",Arrays.asList(task.get("id"),studentNo));
        if(rows.isEmpty() || !studentName.equals(rows.get(0).get("studentName"))) throw new ServiceException("学号或姓名不匹配，或不在本次作业名单中");
        Map<String,Object> record=rows.get(0);
        if(record.get("receiptToken")==null) {
            if("cancelled".equals(task.get("state"))) throw new ServiceException("作业已取消");
            token=newToken(); jdbc.update("UPDATE teach_homework_submission SET ReceiptToken=? WHERE Id=?",token,record.get("id")); record.put("receiptToken",token);
        } else if(token==null || !String.valueOf(record.get("receiptToken")).equals(token)) {
            throw new ServiceException("该学生已有个人回执，请使用原设备或填写回执码；丢失时请联系老师重置");
        }
        return ownView(task,record);
    }
    private Map<String,Object> ownView(Map<String,Object> task,Map<String,Object> record) {
        Map<String,Object> result=new LinkedHashMap<>(); result.put("task",taskView(task,false));
        Map<String,Object> work=workView(record); work.remove("taskId"); work.remove("studentId"); work.remove("canRevise");
        work.put("canSubmit",HomeworkRules.canSubmit(task,record));
        result.put("submission",work); result.put("receiptToken",record.get("receiptToken"));
        List<Map<String,Object>> staged=jdbc.queryForList("SELECT FileId AS id,OriginalName AS name,Size AS size,Extension AS extension,1 AS staged FROM teach_homework_file WHERE SubmissionId=? AND Attached=0 ORDER BY CreateTime",record.get("id"));
        result.put("stagedFiles",staged); return result;
    }
    private Map<String,Object>[] studentContext(String token) {
        HomeworkRules.token(token);
        List<Map<String,Object>> matches=query("SELECT TaskId AS taskId FROM teach_homework_submission WHERE ReceiptToken=?",Collections.singletonList(token));
        if(matches.isEmpty()) throw new ServiceException("个人回执码已失效，请联系老师");
        long id=((Number)matches.get(0).get("taskId")).longValue(); Map<String,Object> task=task(id,false,true);
        List<Map<String,Object>> rows=query("SELECT "+WORK+" FROM teach_homework_submission r WHERE r.TaskId=? AND r.ReceiptToken=? FOR UPDATE",Arrays.asList(id,token));
        if(rows.isEmpty()) throw new ServiceException("个人回执码已失效，请联系老师");
        @SuppressWarnings("unchecked") Map<String,Object>[] result=new Map[]{task,rows.get(0)}; return result;
    }
    @Transactional
    public Map<String,Object> submit(String token,String content,List<String> attachments,int expectedVersion) {
        content=HomeworkRules.text(content,10000,"作业正文",false); attachments=HomeworkRules.ids(attachments);
        if(content.isEmpty() && attachments.isEmpty()) throw new ServiceException("请填写作业正文或上传附件");
        Map<String,Object>[] context=studentContext(token); Map<String,Object> task=context[0],record=context[1];
        if(!HomeworkRules.canSubmit(task,record)) throw new ServiceException("当前不能提交：已截止、关闭、批改或修改时限已过，请联系老师");
        int version=((Number)record.get("version")).intValue();
        if(expectedVersion!=version) throw new ServiceException("作业已在其他页面更新，请保存当前内容并刷新后重试");
        if("submitted".equals(record.get("state")) && content.equals(record.get("content")) && attachments.equals(ids(record.get("attachmentIds"))))
            return ownView(task,record);
        if(version>=20) throw new ServiceException("已达到20次提交上限，请联系老师");
        long recordId=((Number)record.get("id")).longValue(),taskId=((Number)task.get("id")).longValue();
        files.validateStudent(attachments,recordId); files.bind(attachments,taskId);
        int late=HomeworkRules.truth(task.get("overdue"))?1:0;
        jdbc.update("INSERT INTO teach_homework_version (SubmissionId,Version,Content,AttachmentIds,IsLate) VALUES (?,?,?,?,?)",recordId,version+1,content,json(attachments),late);
        jdbc.update("UPDATE teach_homework_submission SET State='submitted',Content=?,AttachmentIds=?,Version=?,SubmittedAt=NOW(),IsLate=?,Score=NULL,Feedback=NULL,ReviewedAt=NULL,ReturnUntil=NULL,ReturnReason=NULL WHERE Id=?",
            content,json(attachments),version+1,late,recordId);
        return ownView(task,record(taskId,recordId,false));
    }
    @Transactional
    public Map<String,Object> uploadStudent(String token,MultipartFile file) {
        Map<String,Object>[] context=studentContext(token);
        if(!HomeworkRules.canSubmit(context[0],context[1])) throw new ServiceException("当前不能上传附件，请联系老师");
        return files.store(file,((Number)context[0].get("id")).longValue(),((Number)context[1].get("id")).longValue());
    }
}
