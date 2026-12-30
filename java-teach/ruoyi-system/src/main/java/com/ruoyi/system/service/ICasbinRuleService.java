package com.ruoyi.system.service;

import java.util.List;

import com.ruoyi.system.domain.vo.CasbinRuleVo;

public interface ICasbinRuleService
{
    /**
     * 根据角色标识获取策略路径列表
     */
    List<CasbinRuleVo> getPolicyPathByRoleId(String roleKey);
}