package com.ruoyi.teach.service.impl;

import com.github.pagehelper.Page;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.MapstructUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.bo.SysUserQuery;
import com.ruoyi.teach.domain.dto.bo.ProjectInfoBo;
import com.ruoyi.teach.domain.dto.bo.ProjectInfoQuery;
import com.ruoyi.teach.domain.dto.vo.ProjectInfoVo;
import com.ruoyi.teach.domain.entity.ProjectInfo;
import com.ruoyi.teach.mapper.ProjectInfoMapper;
import com.ruoyi.teach.service.IProjectInfoService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;
import java.math.BigDecimal;
import java.util.Arrays;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 项目信息 Service 实现
 *
 * @author ruoyi
 */
@Service
@RequiredArgsConstructor
public class ProjectInfoServiceImpl implements IProjectInfoService {

    private final ProjectInfoMapper projectInfoMapper;
    private final ResearchSupport researchSupport;

    // ==================== 查询 ====================

//    @Override
//    public List<ProjectInfo> list(ProjectInfoQuery query) {
//        return projectInfoMapper.selectByCondition(query);
//    }

    @Override
    public List<ProjectInfoVo> list(ProjectInfoQuery query) {
        validateQuery(query);
        List<ProjectInfo> list = projectInfoMapper.selectByCondition(query);
        List<ProjectInfoVo> voList = MapstructUtils.convert(list, ProjectInfoVo.class);
        // MapstructUtils.convert 会把 Page<ProjectInfo> 转成普通 ArrayList，丢失分页信息；
        // 这里把 total/pageNum/pageSize 转移到新的 Page<Vo>，保证 PageInfo.getTotal() 能正确取到总数
        if (list instanceof Page) {
            Page<ProjectInfo> page = (Page<ProjectInfo>) list;
            Page<ProjectInfoVo> voPage = new Page<>(page.getPageNum(), page.getPageSize());
            voPage.setTotal(page.getTotal());
            voPage.addAll(voList);
            return voPage;
        }
        return voList;
    }

    @Override
    public ProjectInfo getById(Integer id) {
        ProjectInfo entity = projectInfoMapper.selectById(id);
        if (entity == null) {
            throw new ServiceException("项目不存在或已删除");
        }
        return entity;
    }

    // ==================== 新增 ====================

    @Override
    public int add(ProjectInfoBo req) {
        validate(req);
        ProjectInfo entity = new ProjectInfo();
        org.springframework.beans.BeanUtils.copyProperties(req, entity);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setUpdateBy(SecurityUtils.getUsername());
        try { return projectInfoMapper.insert(entity); }
        catch (DuplicateKeyException e) { throw new ServiceException("项目编号已存在"); }
    }

    // ==================== 修改 ====================

    @Override
    public int update(ProjectInfoBo req) {
        if (req.getId() == null) {
            throw new ServiceException("项目ID不能为空");
        }
        // 校验存在且未删除
        getById(req.getId());

        validate(req);

        ProjectInfo entity = new ProjectInfo();
        org.springframework.beans.BeanUtils.copyProperties(req, entity);
        entity.setUpdateBy(SecurityUtils.getUsername());
        int rows;
        try { rows = projectInfoMapper.update(entity); }
        catch (DuplicateKeyException e) { throw new ServiceException("项目编号已存在"); }
        if (rows == 0) {
            throw new ServiceException("修改失败，数据不存在或已删除");
        }
        return rows;
    }

    // ==================== 删除 ====================

    @Override
    @Transactional
    public int remove(Integer id) {
        checkDelete(id);
        return projectInfoMapper.softDeleteById(id, SecurityUtils.getUsername());
    }

    @Override
    @Transactional
    public int removeBatch(List<Integer> ids) {
        if (CollectionUtils.isEmpty(ids) || ids.size()>100 || ids.contains(null)) throw new ServiceException("请选择1至100个项目");
        ids = new ArrayList<>(new java.util.TreeSet<>(ids));
        for (Integer id : ids) checkDelete(id);
        return projectInfoMapper.softDeleteByIds(ids, SecurityUtils.getUsername());
    }

    /**
     * 导出专用：不调用 startPage，全量查询匹配条件的数据。
     * mapper.selectByCondition 的 XML 未引用 pageNum/pageSize，传 null 不影响 SQL。
     */
    @Override
    public List<ProjectInfo> findForExport(ProjectInfoQuery query)
    {
        if (query == null) {
            return Collections.emptyList();
        }
        validateQuery(query);
        return projectInfoMapper.selectByCondition(query);
    }

    private void checkDelete(Integer id) {
        if (id == null || projectInfoMapper.lockById(id) == null) throw new ServiceException("项目不存在或已删除");
        if (projectInfoMapper.countPapers(id)>0) throw new ServiceException("项目存在关联论文，请先调整论文所属项目后再删除");
    }

    private void validateQuery(ProjectInfoQuery query) {
        if (query == null) throw new ServiceException("查询参数无效");
        if (query.getPrjName()!=null && query.getPrjName().length()>100) throw new ServiceException("项目名称搜索过长");
        if (query.getPrjCode()!=null && query.getPrjCode().length()>100) throw new ServiceException("项目编号搜索过长");
        if (!Arrays.asList("createTime","startDate","endDate").contains(query.getSortBy()) ||
            !Arrays.asList("asc","desc").contains(query.getSortOrder())) throw new ServiceException("排序参数无效");
        if (query.getPrjStatus()!=null && !query.getPrjStatus().isEmpty() && !ResearchSupport.STATUSES.contains(query.getPrjStatus()))
            throw new ServiceException("项目状态筛选无效");
        if (query.getPrjType()!=null && !query.getPrjType().isEmpty() && !query.getPrjType().matches("[1-5]"))
            throw new ServiceException("项目类别筛选无效");
    }

    private void validate(ProjectInfoBo req) {
        if (req == null) throw new ServiceException("项目内容不能为空");
        req.setPrjCode(text(req.getPrjCode(), "项目编号", 100, true));
        req.setPrjName(text(req.getPrjName(), "项目名称", 100, true));
        req.setPrjDesc(text(req.getPrjDesc(), "项目描述", 2000, false));
        req.setRemark(text(req.getRemark(), "备注", 1000, false));
        if (req.getPrjType()==null || req.getPrjType()<1 || req.getPrjType()>5) throw new ServiceException("请选择项目类别");
        if (!ResearchSupport.STATUSES.contains(req.getPrjStatus())) throw new ServiceException("项目状态无效");
        if (req.getStartDate()==null || req.getEndDate()==null) throw new ServiceException("请填写开始和结束日期");
        if (req.getStartDate().after(req.getEndDate())) throw new ServiceException("结束日期不能早于开始日期");
        BigDecimal money = req.getMoney();
        if (money==null || money.signum()<0 || money.scale()>2 || money.compareTo(new BigDecimal("9999999999.99"))>0)
            throw new ServiceException("预算须为非负金额，最多两位小数，上限9999999999.99元");
        if (projectInfoMapper.countByCode(req.getPrjCode(), req.getId())>0) throw new ServiceException("项目编号已存在");
        req.setManager(researchSupport.leaderName(req.getLeaderId()));
        req.setAttachment(text(req.getAttachment(), "附件路径", 500, false));
        researchSupport.validateFile(req.getAttachment(), false);
    }

    private String text(String value, String label, int max, boolean required) {
        String result = value==null ? "" : value.trim();
        if (required && result.isEmpty()) throw new ServiceException(label+"不能为空");
        if (result.length()>max) throw new ServiceException(label+"最多"+max+"个字符");
        return result;
    }
}
