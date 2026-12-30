package com.ruoyi.teach.service.impl;

import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class HomeworkFiles {
    private final JdbcTemplate jdbc;
    private static final Set<String> EXTENSIONS=new HashSet<>(Arrays.asList("pdf","txt","doc","docx","xls","xlsx","ppt","pptx","png","jpg","jpeg","zip"));
    private static final String META="FileId AS id,OriginalName AS name,Size AS size,Extension AS extension,(Attached=0) AS staged";
    public static String extension(String originalName) {
        String name=originalName==null?"":originalName.replace('\\','/'); name=name.substring(name.lastIndexOf('/')+1).trim();
        if(name.isEmpty() || name.length()>255 || name.contains("\r") || name.contains("\n")) throw new ServiceException("附件文件名无效");
        int dot=name.lastIndexOf('.'); String ext=dot<0?"":name.substring(dot+1).toLowerCase(Locale.ROOT);
        if(!EXTENSIONS.contains(ext)) throw new ServiceException("附件仅支持PDF、Office、文本、图片和ZIP文件");
        return ext;
    }
    private Path root() {
        Path profile=Paths.get(RuoYiConfig.getProfile()).toAbsolutePath().normalize();
        if(profile.getParent()==null) throw new ServiceException("请配置有效的上传目录");
        return profile.resolveSibling("homework-files");
    }
    public Path path(Map<String,Object> file) {
        String stored=String.valueOf(file.get("StorageName"));
        if(!stored.matches("[a-f0-9]{32}\\.[a-z0-9]+")) throw new ServiceException("附件存储信息无效");
        Path result=root().resolve(stored).normalize();
        if(!result.startsWith(root()) || !Files.isRegularFile(result)) throw new ServiceException("附件不存在");
        return result;
    }
    public List<Map<String,Object>> metadata(List<String> ids) {
        HomeworkRules.ids(ids); List<Map<String,Object>> result=new ArrayList<>();
        for(String id:ids) {
            List<Map<String,Object>> rows=jdbc.queryForList("SELECT "+META+" FROM teach_homework_file WHERE FileId=?",id);
            if(!rows.isEmpty()) result.add(rows.get(0));
        }
        return result;
    }
    @Transactional
    public Map<String,Object> store(MultipartFile file,Long taskId,Long submissionId) {
        if(file==null || file.isEmpty() || file.getSize()>10L*1024*1024) throw new ServiceException("附件不能为空，且不能超过10MB");
        String original=file.getOriginalFilename()==null?"":file.getOriginalFilename().replace('\\','/'); original=original.substring(original.lastIndexOf('/')+1).trim();
        String ext=extension(original),kind=submissionId==null?"teacher":"student",owner=submissionId==null?SecurityUtils.getUsername():null;
        Long staged=submissionId==null?jdbc.queryForObject("SELECT COUNT(*) FROM teach_homework_file WHERE OwnerUsername=? AND TaskId IS NULL AND Attached=0",new Object[]{owner},Long.class):
            jdbc.queryForObject("SELECT COUNT(*) FROM teach_homework_file WHERE SubmissionId=? AND Attached=0",new Object[]{submissionId},Long.class);
        if(staged!=null && staged>=(submissionId==null?20:10)) throw new ServiceException("未提交附件过多，请先移除不需要的附件");
        String id=UUID.randomUUID().toString().replace("-",""),stored=id+"."+ext; Path target=root().resolve(stored);
        try {
            Files.createDirectories(root());
            try(java.io.InputStream stream=file.getInputStream()) { Files.copy(stream,target); }
            jdbc.update("INSERT INTO teach_homework_file (FileId,TaskId,SubmissionId,OwnerUsername,Kind,OriginalName,StorageName,Extension,Size) VALUES (?,?,?,?,?,?,?,?,?)",
                id,taskId,submissionId,owner,kind,original,stored,ext,file.getSize());
        } catch(Exception e) {
            try { Files.deleteIfExists(target); } catch(IOException ignored) { }
            if(e instanceof ServiceException) throw (ServiceException)e;
            throw new ServiceException("附件上传失败，请重试");
        }
        return metadata(Collections.singletonList(id)).get(0);
    }
    public void validateTeacher(List<String> ids,Long taskId) {
        for(String id:HomeworkRules.ids(ids)) {
            List<Object> args=new ArrayList<>(Arrays.asList(id,taskId));
            String owner=""; if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) { owner=" AND OwnerUsername=?"; args.add(SecurityUtils.getUsername()); }
            List<Map<String,Object>> rows=jdbc.queryForList("SELECT FileId FROM teach_homework_file WHERE FileId=? AND Kind='teacher' AND (TaskId IS NULL OR TaskId=?)"+owner+" FOR UPDATE",args.toArray());
            if(rows.isEmpty()) throw new ServiceException("作业附件不存在或不属于当前老师");
        }
    }
    public void validateStudent(List<String> ids,long recordId) {
        for(String id:HomeworkRules.ids(ids)) {
            List<Map<String,Object>> rows=jdbc.queryForList("SELECT FileId FROM teach_homework_file WHERE FileId=? AND SubmissionId=? AND Kind='student' FOR UPDATE",id,recordId);
            if(rows.isEmpty()) throw new ServiceException("提交附件不存在或不属于本人");
        }
    }
    public void bind(List<String> ids,long taskId) {
        for(String id:ids) jdbc.update("UPDATE teach_homework_file SET TaskId=?,Attached=1 WHERE FileId=?",taskId,id);
    }
    public Map<String,Object> teacherFile(String id) {
        HomeworkRules.ids(Collections.singletonList(id)); List<Object> args=new ArrayList<>(); args.add(id);
        String owner="";
        if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) { owner=" AND (t.CreateBy=? OR (f.TaskId IS NULL AND f.OwnerUsername=?))"; args.add(SecurityUtils.getUsername()); args.add(SecurityUtils.getUsername()); }
        List<Map<String,Object>> rows=jdbc.queryForList("SELECT f.* FROM teach_homework_file f LEFT JOIN teach_homework t ON t.Id=f.TaskId WHERE f.FileId=?"+owner,args.toArray());
        if(rows.isEmpty()) throw new ServiceException("附件不存在或无权访问"); return rows.get(0);
    }
    public Map<String,Object> studentFile(String token,String id) {
        HomeworkRules.token(token); HomeworkRules.ids(Collections.singletonList(id));
        List<Map<String,Object>> rows=jdbc.queryForList("SELECT f.* FROM teach_homework_file f JOIN teach_homework_submission r ON r.TaskId=f.TaskId AND r.ReceiptToken=?"+
            " WHERE f.FileId=? AND (f.Kind='teacher' OR f.SubmissionId=r.Id)",token,id);
        if(rows.isEmpty()) throw new ServiceException("附件不存在或无权访问"); return rows.get(0);
    }
    @Transactional
    public void deleteStaged(Map<String,Object> file) {
        List<Map<String,Object>> current=jdbc.queryForList("SELECT * FROM teach_homework_file WHERE FileId=? FOR UPDATE",file.get("FileId"));
        if(current.isEmpty()) throw new ServiceException("附件不存在");
        file=current.get(0);
        if(HomeworkRules.truth(file.get("Attached"))) throw new ServiceException("已提交附件保留在历史记录中，不能删除");
        Path stored=path(file);
        try { Files.deleteIfExists(stored); } catch(IOException e) { throw new ServiceException("附件删除失败"); }
        jdbc.update("DELETE FROM teach_homework_file WHERE FileId=? AND Attached=0",file.get("FileId"));
    }
}
