package com.ruoyi.teach.service;

import com.ruoyi.teach.domain.dto.bo.ProjectInfoBo;
import com.ruoyi.teach.domain.dto.bo.ProjectInfoQuery;
import com.ruoyi.teach.domain.dto.vo.ProjectInfoVo;
import com.ruoyi.teach.domain.entity.ProjectInfo;

import java.util.List;

/**
 * 项目信息 Service 接口
 *
 * @author ruoyi
 */
public interface IProjectInfoService {

    // ==================== 查询 ====================

    /**
     * 条件查询（分页由 Controller 层 PageHelper 控制）
     */
//    List<ProjectInfo> list(ProjectInfoQuery query);

    List<ProjectInfoVo> list(ProjectInfoQuery query);

    /**
     * 根据 ID 查询
     */
    ProjectInfo getById(Integer id);

    // ==================== 新增 ====================

    /**
     * 导出查询条件
     */
    List<ProjectInfo> findForExport(ProjectInfoQuery query);

    /**
     * 新增项目信息
     */
    int add(ProjectInfoBo req);

    // ==================== 修改 ====================

    /**
     * 修改项目信息
     */
    int update(ProjectInfoBo req);

    // ==================== 删除 ====================

    /**
     * 软删除单个
     */
    int remove(Integer id);

    /**
     * 批量软删除
     */
    int removeBatch(List<Integer> ids);
}