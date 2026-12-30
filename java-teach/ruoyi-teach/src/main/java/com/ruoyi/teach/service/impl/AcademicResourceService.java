package com.ruoyi.teach.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.teach.domain.model.AcademicResource;
import com.ruoyi.teach.domain.model.AcademicResource.Field;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AcademicResourceService {
    private final JdbcTemplate jdbc;

    private String scope(List<Object> args) {
        if (SecurityUtils.isAdmin(SecurityUtils.getUserId())) return "";
        args.add(SecurityUtils.getUsername());
        return " AND CreateBy=?";
    }
    private String columns(AcademicResource r) {
        return "`" + r.idColumn + "` AS id," + r.fields.stream()
            .map(f -> "`"+f.column+"` AS `"+f.key+"`").collect(Collectors.joining(","))
            + ",CreateBy AS createBy,UpdateBy AS updateBy,CreateTime AS createTime,UpdateTime AS updateTime";
    }
    private List<Map<String,Object>> query(String sql, List<Object> args) {
        return jdbc.query(sql, args.toArray(), (rs,index) -> {
            Map<String,Object> result = new LinkedHashMap<>();
            ResultSetMetaData meta = rs.getMetaData();
            for (int i=1;i<=meta.getColumnCount();i++) {
                Object value=rs.getObject(i);
                if (value instanceof Boolean) value=(Boolean)value ? "1" : "0";
                if (value instanceof java.util.Date) value=rs.getString(i).replaceAll("\\.0$", "");
                result.put(meta.getColumnLabel(i),value);
            }
            return result;
        });
    }
    public Map<String,Object> list(String type, String keyword, int pageNum, int pageSize) {
        return list(type,keyword,pageNum,pageSize,Collections.emptyMap());
    }
    public Map<String,Object> list(String type, String keyword, int pageNum, int pageSize, Map<String,String> filters) {
        AcademicResource r=AcademicResource.get(type);
        if (pageNum<1 || pageNum>100000 || pageSize<1 || pageSize>100) throw new ServiceException("分页参数无效");
        if (keyword!=null && keyword.length()>200) throw new ServiceException("搜索内容过长");
        List<Object> args=new ArrayList<>();
        String where=" WHERE DeleteTime IS NULL"+scope(args);
        if (type.equals("paper")) {
            String projectId=filters.get("ProjectId");
            if (projectId!=null && !projectId.isEmpty()) {
                if (!projectId.matches("[1-9][0-9]{0,8}")) throw new ServiceException("所属项目筛选无效");
                where+=" AND ProjectId=?"; args.add(Integer.parseInt(projectId));
            }
        }
        if (type.equals("student")) {
            for (Field field:r.fields) {
                if (!Arrays.asList("ClassName","Grade","Status").contains(field.column)) continue;
                String value=filters.get(field.column);
                if (value==null || value.trim().isEmpty()) continue;
                value=value.trim();
                if (value.length()>field.maxLength || (field.type.equals("select") && !field.options.contains(value)))
                    throw new ServiceException(field.label+"筛选条件无效");
                where+=" AND `"+field.column+"`=?"; args.add(value);
            }
        }
        if (keyword!=null && !keyword.trim().isEmpty()) {
            List<Field> searchable=r.fields.stream().filter(f -> f.type.equals("text")).collect(Collectors.toList());
            where+=" AND ("+searchable.stream().map(f -> "INSTR(`"+f.column+"`,?)>0").collect(Collectors.joining(" OR "))+")";
            for (Field ignored:searchable) args.add(keyword.trim());
        }
        Long total=jdbc.queryForObject("SELECT COUNT(*) FROM `"+r.table+"`"+where,args.toArray(),Long.class);
        args.add(pageSize); args.add((pageNum-1)*pageSize);
        List<Map<String,Object>> rows=query("SELECT "+columns(r)+" FROM `"+r.table+"`"+where+" ORDER BY `"+r.idColumn+"` DESC LIMIT ? OFFSET ?",args);
        Map<String,Object> result=new LinkedHashMap<>();
        result.put("data",rows); result.put("total",total); result.put("pageNum",pageNum); result.put("pageSize",pageSize);
        return result;
    }
    public Map<String,Object> detail(String type, long id) {
        AcademicResource r=AcademicResource.get(type);
        List<Object> args=new ArrayList<>(); args.add(id);
        List<Map<String,Object>> rows=query("SELECT "+columns(r)+" FROM `"+r.table+"` WHERE `"+r.idColumn+"`=? AND DeleteTime IS NULL"+scope(args),args);
        if (rows.isEmpty()) throw new ServiceException("记录不存在、已删除或无权访问");
        return rows.get(0);
    }
    private Map<String,Object> validate(AcademicResource r, Map<String,Object> input) {
        Map<String,Object> values=new LinkedHashMap<>();
        for (Field f:r.fields) {
            Object raw=input.get(f.key);
            String value=raw==null?"":String.valueOf(raw).trim();
            if (f.required && value.isEmpty()) throw new ServiceException("请填写"+f.label);
            if (value.isEmpty()) { values.put(f.column,null); continue; }
            if (f.maxLength>0 && value.length()>f.maxLength) throw new ServiceException(f.label+"最多"+f.maxLength+"个字符");
            if (f.type.equals("select") && !f.options.contains(value)) throw new ServiceException(f.label+"选项无效");
            Object converted=value;
            try {
                if (f.type.equals("date")) converted=Date.valueOf(LocalDate.parse(value));
                if (f.type.equals("number") || f.type.equals("decimal")) {
                    BigDecimal n=new BigDecimal(value);
                    if (n.signum()<0 || n.compareTo(new BigDecimal("1000000"))>0) throw new IllegalArgumentException();
                    if (f.type.equals("number")) converted=n.intValueExact();
                    else { if (n.scale()>2 || n.compareTo(new BigDecimal("99.99"))>0) throw new IllegalArgumentException(); converted=n; }
                }
            } catch (Exception e) { throw new ServiceException(f.label+"格式或数值范围无效"); }
            if (r.key.equals("paper") && f.type.equals("file")) new ResearchSupport(jdbc).validateFile(value,true);
            if (!r.key.equals("paper") && f.type.equals("file") && (value.contains("..") || !value.matches("/profile/upload/[a-zA-Z0-9/_\\-.]+")))
                throw new ServiceException("请先上传本地课表文件");
            if (f.type.equals("file") && !value.toLowerCase(Locale.ROOT).matches(".*\\.(pdf|png|jpg|jpeg|doc|docx|xls|xlsx)$"))
                throw new ServiceException("课表仅支持图片、PDF、Word和Excel文件");
            values.put(f.column,converted);
        }
        checkDates(values,"ApplicationDate","PublishDate");
        checkDates(values,"ApplicationDate","AuthorizationDate");
        checkDates(values,"CompletionDate","PublishDate");
        checkDates(values,"CompletionDate","RegistrationDate");
        if (r.key.equals("patent") && "已授权".equals(values.get("Status")) && values.get("AuthorizationDate")==null)
            throw new ServiceException("已授权专利请填写授权日期");
        if (r.key.equals("copyright") && "已登记".equals(values.get("Status")) &&
            (values.get("RegistrationNumber")==null || values.get("RegistrationDate")==null))
            throw new ServiceException("已登记软著请填写登记号和登记日期");
        if (r.key.equals("course") && values.get("MaxStudents")!=null && values.get("CurrentStudents")!=null &&
            ((Number)values.get("CurrentStudents")).intValue()>((Number)values.get("MaxStudents")).intValue())
            throw new ServiceException("当前人数不能超过人数上限");
        if (r.key.equals("student")) {
            if (!String.valueOf(values.get("StudentNo")).matches("[A-Za-z0-9][A-Za-z0-9_-]{1,31}"))
                throw new ServiceException("学号须为2至32位字母、数字、下划线或短横线");
            if (!String.valueOf(values.get("Grade")).matches("(?:19|20)[0-9]{2}"))
                throw new ServiceException("入学年级请填写四位年份，如2026");
            if (values.get("Phone")!=null && !String.valueOf(values.get("Phone")).matches("[+0-9][0-9() +\\-]{5,24}"))
                throw new ServiceException("联系电话格式无效");
            if (values.get("Email")!=null && !String.valueOf(values.get("Email")).matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
                throw new ServiceException("邮箱格式无效");
        }
        return values;
    }
    private void checkDates(Map<String,Object> values,String start,String end) {
        if (values.get(start)!=null && values.get(end)!=null && ((Date)values.get(start)).after((Date)values.get(end)))
            throw new ServiceException("结束日期不能早于开始日期");
    }
    @Transactional
    public long save(String type, Long id, Map<String,Object> input) {
        AcademicResource r=AcademicResource.get(type);
        if (id!=null) detail(type,id);
        Map<String,Object> values=validate(r,input);
        if (type.equals("paper")) {
            if (values.get("ProjectId")!=null) new ResearchSupport(jdbc).projectExists(((Number)values.get("ProjectId")).intValue());
            if (values.get("IsRepresentative")==null) values.put("IsRepresentative","0");
        }
        if (id==null) {
            values.put("CreateBy",SecurityUtils.getUsername());
            if (type.equals("course")) values.put("TeacherId",SecurityUtils.getUserId());
            if (type.equals("schedule")) { values.put("UserId",SecurityUtils.getUserId()); values.put("Username",SecurityUtils.getUsername()); }
        }
        values.put("UpdateBy",SecurityUtils.getUsername());
        if (id==null) {
            String sql="INSERT INTO `"+r.table+"` ("+values.keySet().stream().map(k->"`"+k+"`").collect(Collectors.joining(","))+
                ",CreateTime,UpdateTime) VALUES ("+String.join(",",Collections.nCopies(values.size(),"?"))+",NOW(),NOW())";
            GeneratedKeyHolder key=new GeneratedKeyHolder();
            try { jdbc.update(connection->{
                PreparedStatement statement=connection.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
                int i=1; for(Object value:values.values()) statement.setObject(i++,value);
                return statement;
            },key); } catch (DuplicateKeyException e) { throw duplicateMessage(r); }
            return Objects.requireNonNull(key.getKey()).longValue();
        }
        List<Object> args=new ArrayList<>(values.values()); args.add(id);
        String sql="UPDATE `"+r.table+"` SET "+values.keySet().stream().map(k->"`"+k+"`=?").collect(Collectors.joining(","))+
            ",UpdateTime=NOW() WHERE `"+r.idColumn+"`=? AND DeleteTime IS NULL"+scope(args);
        try {
            if (jdbc.update(sql,args.toArray())!=1) throw new ServiceException("保存失败，请刷新后重试");
        } catch (DuplicateKeyException e) { throw duplicateMessage(r); }
        return id;
    }
    private ServiceException duplicateMessage(AcademicResource resource) {
        return new ServiceException(resource.key.equals("student") ? "学号已存在，请勿重复录入" : "记录重复，请检查编号");
    }
    @Transactional
    public void delete(String type,long id) {
        AcademicResource r=AcademicResource.get(type); detail(type,id);
        List<Object> args=new ArrayList<>(); args.add(SecurityUtils.getUsername()); args.add(id);
        if (jdbc.update("UPDATE `"+r.table+"` SET DeleteTime=NOW(),UpdateTime=NOW(),UpdateBy=? WHERE `"+r.idColumn+"`=? AND DeleteTime IS NULL"+scope(args),args.toArray())!=1)
            throw new ServiceException("删除失败，请刷新后重试");
    }
}
