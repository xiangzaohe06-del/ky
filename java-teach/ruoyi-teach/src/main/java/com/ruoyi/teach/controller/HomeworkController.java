package com.ruoyi.teach.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RateLimiter;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.LimitType;
import com.ruoyi.teach.domain.dto.bo.HomeworkRequest;
import com.ruoyi.teach.service.impl.HomeworkFiles;
import com.ruoyi.teach.service.impl.HomeworkService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/homework")
public class HomeworkController {
    private final HomeworkService service;
    private final HomeworkFiles files;
    @Data public static class AccessBody { private String code; private String studentNo; private String studentName; private String receiptToken; }
    @Data public static class SubmitBody { private String receiptToken; private String content; private List<String> attachments=new ArrayList<>(); private int expectedVersion; }
    @Data public static class ReviewBody { private int version; private BigDecimal score; private String feedback; private Integer hours=48; }
    @GetMapping("/list") public AjaxResult list(@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="") String state,
        @RequestParam(defaultValue="1") int pageNum,@RequestParam(defaultValue="10") int pageSize) { return AjaxResult.success(service.list(keyword,state,pageNum,pageSize)); }
    @PostMapping @Log(title="发布作业",businessType=BusinessType.INSERT)
    public AjaxResult create(@RequestBody HomeworkRequest body) { return AjaxResult.success(service.create(body)); }
    @PutMapping("/{id}") @Log(title="编辑作业",businessType=BusinessType.UPDATE)
    public AjaxResult update(@PathVariable long id,@RequestBody HomeworkRequest body) { service.update(id,body); return AjaxResult.success(); }
    @GetMapping("/{id}") public AjaxResult detail(@PathVariable long id,@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="") String workState,
        @RequestParam(defaultValue="1") int pageNum,@RequestParam(defaultValue="20") int pageSize) { return AjaxResult.success(service.detail(id,keyword,workState,pageNum,pageSize)); }
    @GetMapping("/{id}/submissions/{recordId}") public AjaxResult work(@PathVariable long id,@PathVariable long recordId) { return AjaxResult.success(service.teacherWork(id,recordId)); }
    @PostMapping("/{id}/state/{action}") @Log(title="作业状态变更",businessType=BusinessType.UPDATE)
    public AjaxResult state(@PathVariable long id,@PathVariable String action) { service.changeState(id,action); return AjaxResult.success(); }
    @PostMapping("/{id}/submissions/{recordId}/review") @Log(title="作业批改",businessType=BusinessType.UPDATE)
    public AjaxResult review(@PathVariable long id,@PathVariable long recordId,@RequestBody ReviewBody body) { service.review(id,recordId,body.getVersion(),body.getScore(),body.getFeedback()); return AjaxResult.success(); }
    @PostMapping("/{id}/submissions/{recordId}/return") @Log(title="退回作业",businessType=BusinessType.UPDATE)
    public AjaxResult returnWork(@PathVariable long id,@PathVariable long recordId,@RequestBody ReviewBody body) {
        if(body.getHours()==null) return AjaxResult.error("请填写修改时限");
        service.returnWork(id,recordId,body.getVersion(),body.getHours(),body.getFeedback()); return AjaxResult.success();
    }
    @PostMapping("/{id}/submissions/{recordId}/reset-access") @Log(title="重置作业回执",businessType=BusinessType.UPDATE)
    public AjaxResult reset(@PathVariable long id,@PathVariable long recordId,@RequestBody ReviewBody body) { service.resetAccess(id,recordId,body.getFeedback()); return AjaxResult.success(); }
    @PostMapping("/files") public AjaxResult upload(@RequestParam("file") MultipartFile file) { return AjaxResult.success(files.store(file,null,null)); }
    @DeleteMapping("/files/{fileId}") public AjaxResult deleteFile(@PathVariable String fileId) { files.deleteStaged(files.teacherFile(fileId)); return AjaxResult.success(); }
    @GetMapping("/files/{fileId}") public void download(@PathVariable String fileId,HttpServletResponse response) throws IOException { download(files.teacherFile(fileId),response); }
    @GetMapping("/public/info") @RateLimiter(time=60,count=4000,limitType=LimitType.IP)
    public AjaxResult info(@RequestParam String code) { return AjaxResult.success(service.publicInfo(code)); }
    @PostMapping("/public/access") @RateLimiter(time=60,count=1200,limitType=LimitType.IP)
    public AjaxResult access(@RequestBody AccessBody body,HttpServletResponse response) { response.setHeader("Cache-Control","no-store"); return AjaxResult.success(service.access(body.getCode(),body.getStudentNo(),body.getStudentName(),body.getReceiptToken())); }
    @PostMapping("/public/submit") @RateLimiter(time=60,count=1200,limitType=LimitType.IP)
    public AjaxResult submit(@RequestBody SubmitBody body,HttpServletResponse response) { response.setHeader("Cache-Control","no-store"); return AjaxResult.success(service.submit(body.getReceiptToken(),body.getContent(),body.getAttachments(),body.getExpectedVersion())); }
    @PostMapping("/public/upload") @RateLimiter(time=60,count=1000,limitType=LimitType.IP)
    public AjaxResult studentUpload(@RequestHeader("Homework-Token") String token,@RequestParam("file") MultipartFile file) { return AjaxResult.success(service.uploadStudent(token,file)); }
    @GetMapping("/public/file/{fileId}") @RateLimiter(time=60,count=4000,limitType=LimitType.IP)
    public void studentDownload(@RequestHeader("Homework-Token") String token,@PathVariable String fileId,HttpServletResponse response) throws IOException { download(files.studentFile(token,fileId),response); }
    @DeleteMapping("/public/file/{fileId}") @RateLimiter(time=60,count=1200,limitType=LimitType.IP)
    public AjaxResult studentDelete(@RequestHeader("Homework-Token") String token,@PathVariable String fileId) { files.deleteStaged(files.studentFile(token,fileId)); return AjaxResult.success(); }
    private void download(Map<String,Object> file,HttpServletResponse response) throws IOException {
        Path path=files.path(file);
        response.setContentType("application/octet-stream"); response.setContentLengthLong(Files.size(path));
        response.setHeader("X-Content-Type-Options","nosniff"); response.setHeader("Cache-Control","no-store");
        response.setHeader("Content-Disposition",ContentDisposition.attachment().filename(String.valueOf(file.get("OriginalName")),StandardCharsets.UTF_8).build().toString());
        Files.copy(path,response.getOutputStream());
    }
}
