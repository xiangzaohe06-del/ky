package com.ruoyi.teach.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RateLimiter;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.LimitType;
import com.ruoyi.teach.domain.dto.bo.AttendanceRequest;
import com.ruoyi.teach.service.impl.AttendanceService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/attendance")
public class AttendanceController {
    private final AttendanceService service;
    @Data public static class CheckinBody { private String code; private String studentNo; private String studentName; }
    @Data public static class CorrectionBody { private String status; private String remark; }
    @GetMapping("/classes") public AjaxResult classes() { return AjaxResult.success(service.classes()); }
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="") String state,
        @RequestParam(defaultValue="1") int pageNum,@RequestParam(defaultValue="10") int pageSize) {
        return AjaxResult.success(service.list(keyword,state,pageNum,pageSize));
    }
    @PostMapping
    @Log(title="发布课堂签到",businessType=BusinessType.INSERT)
    public AjaxResult create(@RequestBody AttendanceRequest body) { return AjaxResult.success(service.create(body)); }
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable long id,@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="") String recordStatus,
        @RequestParam(defaultValue="1") int pageNum,@RequestParam(defaultValue="20") int pageSize) {
        return AjaxResult.success(service.detail(id,keyword,recordStatus,pageNum,pageSize));
    }
    @PostMapping("/{id}/close")
    @Log(title="结束课堂签到",businessType=BusinessType.UPDATE)
    public AjaxResult close(@PathVariable long id) { service.end(id,false); return AjaxResult.success(); }
    @PostMapping("/{id}/cancel")
    @Log(title="取消课堂签到",businessType=BusinessType.UPDATE)
    public AjaxResult cancel(@PathVariable long id) { service.end(id,true); return AjaxResult.success(); }
    @PutMapping("/{id}/records/{recordId}")
    @Log(title="更正课堂出勤",businessType=BusinessType.UPDATE)
    public AjaxResult correct(@PathVariable long id,@PathVariable long recordId,@RequestBody CorrectionBody body) {
        service.correct(id,recordId,body.getStatus(),body.getRemark()); return AjaxResult.success();
    }
    @GetMapping("/public/info")
    @RateLimiter(time=60,count=4000,limitType=LimitType.IP)
    public AjaxResult info(@RequestParam String code) { return AjaxResult.success(service.publicInfo(code)); }
    @PostMapping("/public/checkin")
    @RateLimiter(time=60,count=1200,limitType=LimitType.IP)
    public AjaxResult checkin(@RequestBody CheckinBody body) { return AjaxResult.success(service.checkin(body.getCode(),body.getStudentNo(),body.getStudentName())); }
}
