package com.ruoyi.teach.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.teach.domain.model.AcademicResource;
import com.ruoyi.teach.service.impl.AcademicResourceService;
import lombok.RequiredArgsConstructor;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequiredArgsConstructor
@RequestMapping("/academic/{type:paper|patent|copyright|course|schedule|student}")
public class AcademicResourceController {
    private final AcademicResourceService service;
    @GetMapping("/metadata")
    @ApiOperation("教学科研资料表单元数据")
    @PreAuthorize("#type != 'paper' or @ss.hasAnyPermi('research:paper:list,research:paper:add,research:paper:edit')")
    public AjaxResult metadata(@PathVariable String type) { return AjaxResult.success(AcademicResource.get(type)); }
    @GetMapping("/list")
    @ApiOperation("教学科研资料分页查询")
    @PreAuthorize("#type != 'paper' or @ss.hasPermi('research:paper:list')")
    public AjaxResult list(@PathVariable String type,@RequestParam(defaultValue="") String keyword,
        @RequestParam(defaultValue="1") int pageNum,@RequestParam(defaultValue="10") int pageSize,
        @RequestParam(defaultValue="") String className,@RequestParam(defaultValue="") String grade,
        @RequestParam(defaultValue="") String status,@RequestParam(defaultValue="") String projectId) {
        Map<String,String> filters=new LinkedHashMap<>();
        filters.put("ClassName",className); filters.put("Grade",grade); filters.put("Status",status);
        filters.put("ProjectId",projectId);
        return AjaxResult.success(service.list(type,keyword,pageNum,pageSize,filters));
    }
    @GetMapping("/{id}")
    @ApiOperation("教学科研资料详情")
    @PreAuthorize("#type != 'paper' or @ss.hasPermi('research:paper:list')")
    public AjaxResult detail(@PathVariable String type,@PathVariable long id) { return AjaxResult.success(service.detail(type,id)); }
    @PostMapping
    @ApiOperation("新增教学科研资料")
    @PreAuthorize("#type != 'paper' or @ss.hasPermi('research:paper:add')")
    @Log(title="教学科研记录",businessType=BusinessType.INSERT)
    public AjaxResult add(@PathVariable String type,@RequestBody Map<String,Object> body) { return AjaxResult.success(service.save(type,null,body)); }
    @PutMapping("/{id}")
    @ApiOperation("编辑教学科研资料")
    @PreAuthorize("#type != 'paper' or @ss.hasPermi('research:paper:edit')")
    @Log(title="教学科研记录",businessType=BusinessType.UPDATE)
    public AjaxResult update(@PathVariable String type,@PathVariable long id,@RequestBody Map<String,Object> body) { return AjaxResult.success(service.save(type,id,body)); }
    @DeleteMapping("/{id}")
    @ApiOperation("删除教学科研资料")
    @PreAuthorize("#type != 'paper' or @ss.hasPermi('research:paper:delete')")
    @Log(title="教学科研记录",businessType=BusinessType.DELETE)
    public AjaxResult delete(@PathVariable String type,@PathVariable long id) { service.delete(type,id); return AjaxResult.success(); }
}
