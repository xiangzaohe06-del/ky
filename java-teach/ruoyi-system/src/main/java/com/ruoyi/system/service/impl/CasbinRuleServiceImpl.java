package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;

import com.ruoyi.common.core.domain.entity.CasbinRule;
import com.ruoyi.system.domain.vo.CasbinRuleVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.system.mapper.CasbinRuleMapper;
import com.ruoyi.system.service.ICasbinRuleService;

@Service
public class CasbinRuleServiceImpl implements ICasbinRuleService
{
    @Autowired
    private CasbinRuleMapper casbinRuleMapper;

    @Override
    public List<CasbinRuleVo> getPolicyPathByRoleId(String roleKey)
    {
        List<CasbinRule> listRules = casbinRuleMapper.selectByRoleKey(roleKey);
        List<CasbinRuleVo> listRulesTab = new ArrayList<>();

        for (CasbinRule src : listRules)
        {
            CasbinRuleVo row = new CasbinRuleVo();
            row.setId(src.getId());
            row.setMethod(src.getV2());
            row.setPath(src.getV1());
            row.setRoleKey(src.getV0());
            row.setPtype(src.getPtype());
            listRulesTab.add(row);
        }

        return listRulesTab;
    }
}