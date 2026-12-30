package com.ruoyi.teach.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.teach.service.impl.ResearchSupport;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/research/dashboard")
public class ResearchDashboardController {
    private final JdbcTemplate jdbc;
    private final ResearchSupport support;

    @GetMapping
    @ApiOperation("科研实时统计及最近10条动态；按当前用户权限返回数据")
    @PreAuthorize("@ss.hasAnyPermi('research:project:list,research:paper:list')")
    @Transactional(readOnly=true)
    public AjaxResult dashboard() {
        Map<String,Object> result=new LinkedHashMap<>();
        boolean projects=support.can("research:project:list"), papers=support.can("research:paper:list");
        int year=LocalDate.now().getYear();
        String owner=SecurityUtils.isAdmin(SecurityUtils.getUserId()) ? "" : " AND CreateBy=?";
        Object[] ownerArgs=owner.isEmpty()?new Object[0]:new Object[]{SecurityUtils.getUsername()};
        result.put("projectTotal", projects?count("SELECT COUNT(*) FROM project_info WHERE DeleteTime IS NULL"):null);
        result.put("runningProjects", projects?count("SELECT COUNT(*) FROM project_info WHERE DeleteTime IS NULL AND PrjStatus='进行中'"):null);
        result.put("paperTotal", papers?jdbc.queryForObject("SELECT COUNT(*) FROM research_paper WHERE DeleteTime IS NULL"+owner,ownerArgs,Long.class):null);
        result.put("papersThisYear",papers?jdbc.queryForObject("SELECT COUNT(*) FROM research_paper WHERE DeleteTime IS NULL AND YEAR(PublishDate)="+year+owner,ownerArgs,Long.class):null);
        List<Map<String,Object>> trend=new ArrayList<>();
        if (papers) {
            List<Map<String,Object>> rows=jdbc.queryForList("SELECT YEAR(PublishDate) AS year, COUNT(*) AS total FROM research_paper WHERE DeleteTime IS NULL AND YEAR(PublishDate) BETWEEN "+(year-4)+" AND "+year+owner+" GROUP BY YEAR(PublishDate)",ownerArgs);
            for(int y=year-4;y<=year;y++) {
                long total=0;
                for(Map<String,Object> row:rows) if(((Number)row.get("year")).intValue()==y) total=((Number)row.get("total")).longValue();
                Map<String,Object> item=new LinkedHashMap<>(); item.put("year",y); item.put("total",total); trend.add(item);
            }
        }
        result.put("paperTrend",trend);
        List<Map<String,Object>> categories=projects?jdbc.queryForList("SELECT PrjType AS category, COUNT(*) AS value FROM project_info WHERE DeleteTime IS NULL GROUP BY PrjType ORDER BY PrjType"):Collections.emptyList();
        for(Map<String,Object> row:categories) {
            int category=row.get("category")==null?0:((Number)row.get("category")).intValue();
            row.put("name", category>=1 && category<=5 ? ResearchSupport.CATEGORIES.get(category-1):"未分类");
        }
        result.put("categories",categories);
        result.put("leaders",projects?jdbc.queryForList("SELECT COALESCE(NULLIF(Manager,''),'未填写') AS name,COUNT(*) AS value FROM project_info WHERE DeleteTime IS NULL GROUP BY LeaderId,Manager ORDER BY value DESC,name LIMIT 10"):Collections.emptyList());
        // Log summaries only: never return request bodies or login details to the dashboard.
        boolean admin=SecurityUtils.isAdmin(SecurityUtils.getUserId());
        String condition=admin?"":" AND oper_name=?";
        String loginCondition=admin?"":" AND username=?";
        Object[] logArgs=admin?new Object[0]:new Object[]{SecurityUtils.getUsername(),SecurityUtils.getUsername()};
        result.put("activities",jdbc.queryForList("SELECT * FROM (SELECT CONCAT('operation-',oper_id) AS id,title,business_type AS action,oper_name AS actor,DATE_FORMAT(create_time,'%Y-%m-%d %H:%i:%s') AS time,status FROM log_opers WHERE delete_time IS NULL AND create_time IS NOT NULL"+condition+
            " UNION ALL SELECT CONCAT('login-',info_id), '登录',0,username,DATE_FORMAT(login_time,'%Y-%m-%d %H:%i:%s'),status FROM log_logins WHERE delete_time IS NULL AND login_time IS NOT NULL"+loginCondition+
            ") activity ORDER BY time DESC,id DESC LIMIT 10",logArgs));
        return AjaxResult.success(result);
    }

    private Long count(String sql) { return jdbc.queryForObject(sql,Long.class); }
}
