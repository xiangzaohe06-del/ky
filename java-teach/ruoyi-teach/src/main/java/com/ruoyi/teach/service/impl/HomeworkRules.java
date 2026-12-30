package com.ruoyi.teach.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.teach.domain.dto.bo.HomeworkRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public final class HomeworkRules {
    private HomeworkRules() { }
    public static String text(String value,int max,String label,boolean required) {
        String result=value==null?"":value.trim();
        if(required && result.isEmpty()) throw new ServiceException("请填写"+label);
        if(result.length()>max) throw new ServiceException(label+"内容过长");
        return result;
    }
    public static LocalDateTime dateTime(String value) {
        try { LocalDateTime date=LocalDateTime.parse(value.trim().replace(' ','T')); if(date.getNano()!=0) throw new IllegalArgumentException(); return date; }
        catch(Exception e) { throw new ServiceException("截止时间格式无效"); }
    }
    public static void validate(HomeworkRequest request) {
        if(request==null || request.getCourseId()==null || request.getCourseId()<=0) throw new ServiceException("请选择课程");
        text(request.getClassName(),100,"班级",true); text(request.getTitle(),150,"作业标题",true);
        text(request.getDescription(),10000,"作业要求",true); dateTime(request.getDueAt());
        BigDecimal max=request.getMaxScore();
        if(max==null || max.compareTo(BigDecimal.ONE)<0 || max.compareTo(new BigDecimal("100"))>0 || max.scale()>2)
            throw new ServiceException("作业满分须为1至100，最多两位小数");
        ids(request.getAttachments());
    }
    public static List<String> ids(List<String> input) {
        if(input==null) return Collections.emptyList();
        if(input.size()>5 || new HashSet<>(input).size()!=input.size()) throw new ServiceException("每次最多5个附件，且不能重复");
        for(String id:input) if(id==null || !id.matches("[a-f0-9]{32}")) throw new ServiceException("附件编号无效");
        return input;
    }
    public static String token(String value) {
        if(value==null || !value.matches("[a-f0-9]{64}")) throw new ServiceException("个人回执码无效，请重新打开作业");
        return value;
    }
    public static boolean truth(Object value) { return Boolean.TRUE.equals(value) || (value instanceof Number && ((Number)value).intValue()!=0); }
    public static boolean canSubmit(Map<String,Object> task,Map<String,Object> record) {
        if("cancelled".equals(task.get("state")) || "reviewed".equals(record.get("state"))) return false;
        if("returned".equals(record.get("state"))) return truth(record.get("canRevise"));
        return Arrays.asList("open","late").contains(task.get("state"));
    }
    public static void score(BigDecimal score,BigDecimal max) {
        if(score==null || score.signum()<0 || score.compareTo(max)>0 || score.scale()>2)
            throw new ServiceException("评分须在0至作业满分之间，最多两位小数");
    }
}
