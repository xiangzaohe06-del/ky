package com.ruoyi.teach.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.teach.domain.dto.bo.ScoreRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ScoreService {
    private final JdbcTemplate jdbc;
    private final AcademicResourceService resources;
    private static final String COLUMNS="Id AS id,StudentId AS studentId,CourseId AS courseId,StudentNo AS studentNo,"+
        "StudentName AS studentName,ClassName AS className,CourseCode AS courseCode,CourseName AS courseName,"+
        "Semester AS semester,UsualScore AS usualScore,ExamScore AS examScore,UsualWeight AS usualWeight,"+
        "TotalScore AS totalScore,Remark AS remark,CreateBy AS createBy,UpdateBy AS updateBy,"+
        "CreateTime AS createTime,UpdateTime AS updateTime";
    private String scope(List<Object> args) {
        if (SecurityUtils.isAdmin(SecurityUtils.getUserId())) return "";
        args.add(SecurityUtils.getUsername()); return " AND CreateBy=?";
    }
    private List<Map<String,Object>> query(String sql,List<Object> args) {
        return jdbc.query(sql,args.toArray(),(rs,index)->{
            Map<String,Object> row=new LinkedHashMap<>();
            ResultSetMetaData meta=rs.getMetaData();
            for(int i=1;i<=meta.getColumnCount();i++) {
                Object value=rs.getObject(i);
                if(value instanceof java.util.Date) value=rs.getString(i).replaceAll("\\.0$","");
                row.put(meta.getColumnLabel(i),value);
            }
            return row;
        });
    }
    public Map<String,Object> list(String keyword,Long courseId,String className,String semester,String result,int pageNum,int pageSize) {
        if(pageNum<1 || pageNum>100000 || pageSize<1 || pageSize>100) throw new ServiceException("分页参数无效");
        keyword=cleanFilter(keyword,200); className=cleanFilter(className,100); semester=cleanFilter(semester,64);
        List<Object> args=new ArrayList<>();
        String where=" WHERE DeleteTime IS NULL"+scope(args);
        if(courseId!=null) {
            if(courseId<=0) throw new ServiceException("课程参数无效");
            where+=" AND CourseId=?"; args.add(courseId);
        }
        if(!keyword.isEmpty()) {
            where+=" AND (INSTR(StudentNo,?)>0 OR INSTR(StudentName,?)>0 OR INSTR(CourseName,?)>0)";
            args.add(keyword); args.add(keyword); args.add(keyword);
        }
        if(!className.isEmpty()) { where+=" AND ClassName=?"; args.add(className); }
        if(!semester.isEmpty()) { where+=" AND Semester=?"; args.add(semester); }
        if("pass".equals(result)) where+=" AND TotalScore>=60";
        else if("fail".equals(result)) where+=" AND TotalScore<60";
        else if(result!=null && !result.isEmpty()) throw new ServiceException("成绩筛选条件无效");
        Map<String,Object> stats=query("SELECT COUNT(*) AS total,COALESCE(SUM(TotalScore>=60),0) AS passed,"+
            "COALESCE(SUM(TotalScore<60),0) AS failed,COALESCE(ROUND(AVG(TotalScore),2),0) AS average FROM teach_score"+where,args).get(0);
        List<Object> pageArgs=new ArrayList<>(args); pageArgs.add(pageSize); pageArgs.add((pageNum-1)*pageSize);
        Map<String,Object> response=new LinkedHashMap<>();
        response.put("data",query("SELECT "+COLUMNS+" FROM teach_score"+where+" ORDER BY Id DESC LIMIT ? OFFSET ?",pageArgs));
        response.put("total",stats.get("total")); response.put("statistics",stats);
        response.put("pageNum",pageNum); response.put("pageSize",pageSize);
        return response;
    }
    private String cleanFilter(String value,int max) {
        if(value==null) return "";
        if(value.length()>max) throw new ServiceException("筛选内容过长");
        return value.trim();
    }
    public Map<String,Object> detail(long id) {
        List<Object> args=new ArrayList<>(); args.add(id);
        List<Map<String,Object>> rows=query("SELECT "+COLUMNS+" FROM teach_score WHERE Id=? AND DeleteTime IS NULL"+scope(args),args);
        if(rows.isEmpty()) throw new ServiceException("成绩不存在、已删除或无权访问");
        return rows.get(0);
    }
    public static BigDecimal calculate(BigDecimal usual,BigDecimal exam,BigDecimal weight) {
        checkScore(usual,"平时成绩"); checkScore(exam,"期末成绩"); checkScore(weight,"平时成绩权重");
        return usual.multiply(weight).add(exam.multiply(new BigDecimal("100").subtract(weight)))
            .divide(new BigDecimal("100"),2,RoundingMode.HALF_UP);
    }
    private static void checkScore(BigDecimal value,String label) {
        if(value==null || value.signum()<0 || value.compareTo(new BigDecimal("100"))>0 || value.scale()>2)
            throw new ServiceException(label+"须为0至100的数值，最多两位小数");
    }
    @Transactional
    public long save(Long id,ScoreRequest request) {
        if(request==null || request.getStudentId()==null || request.getCourseId()==null ||
            request.getStudentId()<=0 || request.getCourseId()<=0) throw new ServiceException("请选择学生和课程");
        BigDecimal total=calculate(request.getUsualScore(),request.getExamScore(),request.getUsualWeight());
        String remark=request.getRemark()==null?"":request.getRemark().trim();
        if(remark.length()>1000) throw new ServiceException("备注最多1000个字符");
        Map<String,Object> existing=id==null?null:detail(id);
        if(existing!=null && (((Number)existing.get("studentId")).longValue()!=request.getStudentId() ||
            ((Number)existing.get("courseId")).longValue()!=request.getCourseId()))
            throw new ServiceException("修改成绩不能更换课程或学生，请删除后重新录入");
        Map<String,Object> student=resources.detail("student",request.getStudentId());
        Map<String,Object> course=resources.detail("course",request.getCourseId());
        String semester=existing==null?String.valueOf(course.get("semester")):String.valueOf(existing.get("semester"));
        if(semester.equals("null") || semester.trim().isEmpty()) throw new ServiceException("请先在课程管理中填写该课程的学期");
        List<Object> values=new ArrayList<>(Arrays.asList(request.getUsualScore(),request.getExamScore(),request.getUsualWeight(),total,
            remark.isEmpty()?null:remark,SecurityUtils.getUsername()));
        try {
            if(id!=null) {
                values.add(id);
                int changed=jdbc.update("UPDATE teach_score SET UsualScore=?,ExamScore=?,UsualWeight=?,TotalScore=?,Remark=?,UpdateBy=?,UpdateTime=NOW()"+
                    " WHERE Id=? AND DeleteTime IS NULL"+scope(values),values.toArray());
                if(changed!=1) throw new ServiceException("保存失败，请刷新后重试");
                return id;
            }
            List<Object> insert=new ArrayList<>(Arrays.asList(request.getStudentId(),request.getCourseId(),student.get("studentNo"),student.get("studentName"),
                student.get("className"),course.get("courseCode"),course.get("courseName"),semester));
            insert.addAll(values); insert.add(SecurityUtils.getUsername());
            GeneratedKeyHolder key=new GeneratedKeyHolder();
            jdbc.update(connection->{
                PreparedStatement statement=connection.prepareStatement("INSERT INTO teach_score (StudentId,CourseId,StudentNo,StudentName,ClassName,"+
                    "CourseCode,CourseName,Semester,UsualScore,ExamScore,UsualWeight,TotalScore,Remark,UpdateBy,CreateBy) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS);
                for(int i=0;i<insert.size();i++) statement.setObject(i+1,insert.get(i));
                return statement;
            },key);
            return Objects.requireNonNull(key.getKey()).longValue();
        } catch(DuplicateKeyException e) { throw new ServiceException("学生“"+student.get("studentName")+"”在该课程、学期已有成绩，请编辑原记录"); }
    }
    @Transactional
    public List<Long> batch(List<ScoreRequest> requests) {
        if(requests==null || requests.isEmpty() || requests.size()>100) throw new ServiceException("每批请录入1至100条成绩");
        List<Long> ids=new ArrayList<>();
        for(ScoreRequest request:requests) ids.add(save(null,request));
        return ids;
    }
    @Transactional
    public void delete(long id) {
        detail(id);
        List<Object> args=new ArrayList<>(); args.add(SecurityUtils.getUsername()); args.add(id);
        if(jdbc.update("UPDATE teach_score SET DeleteTime=NOW(),UpdateTime=NOW(),UpdateBy=? WHERE Id=? AND DeleteTime IS NULL"+scope(args),args.toArray())!=1)
            throw new ServiceException("删除失败，请刷新后重试");
    }
}
