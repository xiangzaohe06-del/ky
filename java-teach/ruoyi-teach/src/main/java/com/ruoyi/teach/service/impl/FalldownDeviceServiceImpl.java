package com.ruoyi.teach.service.impl;

import com.github.pagehelper.Page;
import com.ruoyi.common.utils.MapstructUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.teach.domain.dto.bo.FalldownDeviceBo;
import com.ruoyi.teach.domain.dto.bo.ProjectInfoQuery;
import com.ruoyi.teach.domain.dto.vo.FalldownDeviceVo;
import com.ruoyi.teach.domain.entity.FalldownDevice;
import com.ruoyi.teach.domain.entity.ProjectInfo;
import com.ruoyi.teach.mapper.FalldownDeviceMapper;
import com.ruoyi.teach.service.IFalldownDeviceService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FalldownDeviceServiceImpl implements IFalldownDeviceService {

    private final FalldownDeviceMapper falldownDeviceMapper;

    @Override
    public List<FalldownDeviceVo> findByConditions(String deviceCode, String model, String status, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            return Collections.emptyList();
        }
        List<FalldownDevice> list = falldownDeviceMapper.findByConditions(deviceCode, model, status, pageNum, pageSize);
        List<FalldownDeviceVo> voList = MapstructUtils.convert(list, FalldownDeviceVo.class);
        // MapstructUtils.convert 会把 Page<FalldownDevice> 转成普通 ArrayList，丢失分页信息；
        // 这里把 total/pageNum/pageSize 转移到新的 Page<Vo>，保证 PageInfo.getTotal() 能正确取到总数
        if (list instanceof Page) {
            Page<FalldownDevice> page = (Page<FalldownDevice>) list;
            Page<FalldownDeviceVo> voPage = new Page<>(page.getPageNum(), page.getPageSize());
            voPage.setTotal(page.getTotal());
            voPage.addAll(voList);
            return voPage;
        }
        return voList;
    }

    @Override
    public FalldownDeviceVo findById(Long id) {
        FalldownDevice falldownDevice = falldownDeviceMapper.findById(id);
        return MapstructUtils.convert(falldownDevice, FalldownDeviceVo.class);
    }

    @Override
    public int addFalldownDevice(FalldownDeviceBo bo) {
        FalldownDevice entity = MapstructUtils.convert(bo, FalldownDevice.class);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setUpdateBy(SecurityUtils.getUsername());
        return falldownDeviceMapper.addFalldownDevice(entity);
    }

    @Override
    public int updateFalldownDevice(FalldownDeviceBo bo) {
        FalldownDevice entity = MapstructUtils.convert(bo, FalldownDevice.class);
        entity.setUpdateBy(SecurityUtils.getUsername());
        return falldownDeviceMapper.updateFalldownDevice(entity);
    }

    @Override
    public int deleteFalldownDevice(Long id) {
        return falldownDeviceMapper.deleteFalldownDevice(id);
    }

    @Override
    public int deleteBatch(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids))  {
            return 0;
        }
        return falldownDeviceMapper.deleteByIds(ids);
    }

    /**
     * 导出专用：不调用 startPage，全量查询匹配条件的数据。
     * mapper.selectByCondition 的 XML 未引用 pageNum/pageSize，传 null 不影响 SQL。
     */
    @Override
    public List<FalldownDevice> findForExport(FalldownDeviceBo query)
    {
        if (query == null) {
            return Collections.emptyList();
        }
        return falldownDeviceMapper.findByConditions(query.getDeviceCode(), query.getModel(), query.getStatus(), null, null);
    }
}
