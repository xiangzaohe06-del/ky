package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysPost;
import com.ruoyi.system.domain.bo.SysPostQuery;

/**
 * 岗位信息 服务层
 *
 * @author ruoyi
 */
public interface ISysPostService
{
    /**
     * 查询岗位信息集合
     *
     * @param post 岗位信息
     * @return 岗位列表
     */
    public List<SysPost> selectPostList(SysPost post);

    /**
     * 根据条件分页查询岗位列表
     *
     * <p>分页由 Controller 层 startPage 控制，本方法仅按条件查询。
     * 传入 {@link SysPostQuery} 以避免散落的 @RequestParam。</p>
     *
     * @param query 查询参数 BO
     * @return 岗位列表
     */
    List<SysPost> findByConditions(SysPostQuery query);

    /**
     * 导出：按查询条件全量查询（不分页），返回实体列表以复用 @Excel 注解
     *
     * @param query 查询参数 BO
     * @return 岗位列表
     */
    List<SysPost> findForExport(SysPostQuery query);

    /**
     * 查询所有岗位
     * 
     * @return 岗位列表
     */
    public List<SysPost> selectPostAll();

    /**
     * 通过岗位ID查询岗位信息
     * 
     * @param postId 岗位ID
     * @return 角色对象信息
     */
    public SysPost selectPostById(Long postId);

    /**
     * 根据用户ID获取岗位选择框列表
     * 
     * @param userId 用户ID
     * @return 选中岗位ID列表
     */
    public List<Long> selectPostListByUserId(Long userId);

    public List<SysPost> selectPostListByPostIds(String postIds);

    /**
     * 校验岗位名称
     * 
     * @param post 岗位信息
     * @return 结果
     */
    public boolean checkPostNameUnique(SysPost post);

    /**
     * 校验岗位编码
     * 
     * @param post 岗位信息
     * @return 结果
     */
    public boolean checkPostCodeUnique(SysPost post);

    /**
     * 通过岗位ID查询岗位使用数量
     * 
     * @param postId 岗位ID
     * @return 结果
     */
    public int countUserPostById(Long postId);

    /**
     * 删除岗位信息
     * 
     * @param postId 岗位ID
     * @return 结果
     */
    public int deletePostById(Long postId);

    /**
     * 批量删除岗位信息
     * 
     * @param postIds 需要删除的岗位ID
     * @return 结果
     */
    public int deletePostByIds(Long[] postIds);

    /**
     * 新增保存岗位信息
     * 
     * @param post 岗位信息
     * @return 结果
     */
    public int insertPost(SysPost post);

    /**
     * 修改保存岗位信息
     * 
     * @param post 岗位信息
     * @return 结果
     */
    public int updatePost(SysPost post);
}
