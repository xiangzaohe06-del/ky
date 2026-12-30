package com.ruoyi.teach.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.TeachBaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataPageResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.MapstructUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.teach.domain.dto.bo.*;
import com.ruoyi.teach.domain.dto.vo.ProjectInfoVo;
import com.ruoyi.teach.domain.entity.ProjectInfo;
import com.ruoyi.teach.service.IProjectInfoService;
import com.ruoyi.teach.service.impl.*;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping({"/research/projects", "/research/Project"})
public class ProjectController extends TeachBaseController {
    private final IProjectInfoService projectInfoService;
    private final ResearchSupport support;
    private final AcademicResourceService papers;

    @ApiOperation("项目分页列表，预算单位为元")
    @PreAuthorize("@ss.hasPermi('research:project:list')")
    @GetMapping("/list")
    public TableDataPageResult list(ProjectInfoQuery query,
            @RequestParam(defaultValue="1") int pageNum, @RequestParam(defaultValue="10") int pageSize) {
        if (pageNum<1 || pageNum>100000 || pageSize<1 || pageSize>100) throw new ServiceException("分页参数无效");
        try {
            startPage(pageNum,pageSize);
            return getTableDataPagedResult(projectInfoService.list(query),pageNum,pageSize);
        } finally { clearPage(); }
    }

    @ApiOperation("项目类别、状态、负责人及关联项目选项")
    @PreAuthorize("@ss.hasAnyPermi('research:project:list,research:project:add,research:project:edit,research:paper:list,research:paper:add,research:paper:edit')")
    @GetMapping("/options")
    public AjaxResult options() { return success(support.options()); }

    @ApiOperation("项目全部详情")
    @PreAuthorize("@ss.hasPermi('research:project:list')")
    @GetMapping("/{id:[0-9]+}")
    public AjaxResult detail(@PathVariable Integer id) {
        return success(MapstructUtils.convert(projectInfoService.getById(id), ProjectInfoVo.class));
    }

    @ApiOperation("项目关联论文分页列表")
    @PreAuthorize("@ss.hasPermi('research:paper:list')")
    @GetMapping("/{id:[0-9]+}/papers")
    public AjaxResult papers(@PathVariable Integer id, @RequestParam(defaultValue="1") int pageNum,
            @RequestParam(defaultValue="10") int pageSize) {
        projectInfoService.getById(id);
        return success(papers.list("paper","",pageNum,pageSize,Collections.singletonMap("ProjectId",id.toString())));
    }

    @ApiOperation("新增项目")
    @PreAuthorize("@ss.hasPermi('research:project:add')")
    @Log(title="科研项目", businessType=BusinessType.INSERT)
    @PostMapping({"", "/add"})
    public AjaxResult add(@RequestBody ProjectInfoBo req) { req.setId(null); return toAjax(projectInfoService.add(req)); }

    @ApiOperation("编辑项目")
    @PreAuthorize("@ss.hasPermi('research:project:edit')")
    @Log(title="科研项目", businessType=BusinessType.UPDATE)
    @PutMapping("/{id:[0-9]+}")
    public AjaxResult update(@PathVariable Integer id, @RequestBody ProjectInfoBo req) {
        req.setId(id); return toAjax(projectInfoService.update(req));
    }

    @ApiOperation("兼容旧客户端的项目编辑")
    @PreAuthorize("@ss.hasPermi('research:project:edit')")
    @Log(title="科研项目", businessType=BusinessType.UPDATE)
    @PostMapping("/update")
    public AjaxResult updateLegacy(@RequestBody ProjectInfoBo req) { return toAjax(projectInfoService.update(req)); }

    @ApiOperation("批量删除项目；有关联论文时拒绝删除")
    @PreAuthorize("@ss.hasPermi('research:project:delete')")
    @Log(title="科研项目", businessType=BusinessType.DELETE)
    @DeleteMapping
    public AjaxResult delete(@RequestBody List<Integer> ids) { return toAjax(projectInfoService.removeBatch(ids)); }

    @ApiOperation("导出项目")
    @PreAuthorize("@ss.hasPermi('research:project:export')")
    @Log(title="科研项目", businessType=BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ProjectInfoQuery query) {
        AjaxResult result = new ExcelUtil<>(ProjectInfo.class).exportExcel(projectInfoService.findForExport(query),"项目信息");
        result.put("data", result.get("msg")); return result;
    }
}
