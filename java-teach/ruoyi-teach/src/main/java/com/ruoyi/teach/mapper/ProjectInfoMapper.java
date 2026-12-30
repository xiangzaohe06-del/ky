package com.ruoyi.teach.mapper;

import com.ruoyi.teach.domain.entity.ProjectInfo;
import com.ruoyi.teach.domain.dto.bo.ProjectInfoQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目信息 Mapper
 *
 * @author ruoyi
 */
@Mapper
public interface ProjectInfoMapper {

    // ==================== 查询 ====================

    /**
     * 条件查询（配合 PageHelper 分页使用）
     *
     * @param query 查询条件
     * @return 项目信息列表
     */
    List<ProjectInfo> selectByCondition(@Param("query") ProjectInfoQuery query);

    /**
     * 根据 ID 查询（含软删除过滤，已删除的返回 null）
     *
     * @param id 主键
     * @return 项目信息
     */
    ProjectInfo selectById(@Param("id") Integer id);

    int countByCode(@Param("code") String code, @Param("excludeId") Integer excludeId);

    int countPapers(@Param("id") Integer id);

    Integer lockById(@Param("id") Integer id);

    // ==================== 新增 ====================

    /**
     * 新增项目信息
     *
     * @param entity 项目信息
     * @return 影响行数
     */
    int insert(ProjectInfo entity);

    // ==================== 修改 ====================

    /**
     * 修改项目信息（含软删除过滤，不能修改已删除数据）
     *
     * @param entity 项目信息（必须带 id）
     * @return 影响行数
     */
    int update(ProjectInfo entity);

    // ==================== 删除 ====================

    /**
     * 软删除（将 DeleteTime 置为当前时间）
     *
     * @param id       主键
     * @param updateBy 操作人
     * @return 影响行数
     */
    int softDeleteById(@Param("id") Integer id, @Param("updateBy") String updateBy);

    /**
     * 批量软删除
     *
     * @param ids      主键集合
     * @param updateBy 操作人
     * @return 影响行数
     */
    int softDeleteByIds(@Param("ids") List<Integer> ids, @Param("updateBy") String updateBy);

    /**
     * 物理删除（慎用，仅管理员 / 定时清理调用）
     *
     * @param id 主键
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);
}
