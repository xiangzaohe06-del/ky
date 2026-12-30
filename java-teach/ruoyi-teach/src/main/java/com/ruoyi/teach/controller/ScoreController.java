package com.ruoyi.teach.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.teach.domain.dto.bo.ScoreRequest;
import com.ruoyi.teach.service.impl.ScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/academic/score")
public class ScoreController {
    private final ScoreService service;
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(defaultValue="") String keyword,@RequestParam(required=false) Long courseId,
        @RequestParam(defaultValue="") String className,@RequestParam(defaultValue="") String semester,
        @RequestParam(defaultValue="") String result,@RequestParam(defaultValue="1") int pageNum,
        @RequestParam(defaultValue="10") int pageSize) {
        return AjaxResult.success(service.list(keyword,courseId,className,semester,result,pageNum,pageSize));
    }
    @GetMapping("/{id}") public AjaxResult detail(@PathVariable long id) { return AjaxResult.success(service.detail(id)); }
    @PostMapping
    @Log(title="成绩录入",businessType=BusinessType.INSERT)
    public AjaxResult add(@RequestBody ScoreRequest request) { return AjaxResult.success(service.save(null,request)); }
    @PutMapping("/{id}")
    @Log(title="成绩修改",businessType=BusinessType.UPDATE)
    public AjaxResult update(@PathVariable long id,@RequestBody ScoreRequest request) { return AjaxResult.success(service.save(id,request)); }
    @PostMapping("/batch")
    @Log(title="批量成绩录入",businessType=BusinessType.INSERT)
    public AjaxResult batch(@RequestBody List<ScoreRequest> requests) { return AjaxResult.success(service.batch(requests)); }
    @DeleteMapping("/{id}")
    @Log(title="成绩删除",businessType=BusinessType.DELETE)
    public AjaxResult delete(@PathVariable long id) { service.delete(id); return AjaxResult.success(); }
}
