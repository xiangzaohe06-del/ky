package com.ruoyi.system.mapper;

import com.ruoyi.common.core.domain.entity.CasbinRule;

import java.util.List;


public interface CasbinRuleMapper
{
    /**
     * 根据 roleKey(v0) 查询策略规则
     */
    List<CasbinRule> selectByRoleKey(String roleKey);

    /**
     * 批量插入策略规则（新增角色 API 权限：ptype=p, v0=roleKey, v1=path, v2=method）
     *
     * @param rules 规则列表
     * @return 插入行数
     */
    int batchInsert(List<CasbinRule> rules);

    /**
     * 根据 roleKey(v0) 删除该角色的全部 p 策略（更新/删除角色 API 权限时使用）
     *
     * @param roleKey 角色代码
     * @return 删除行数
     */
    int deleteByRoleKey(String roleKey);
}