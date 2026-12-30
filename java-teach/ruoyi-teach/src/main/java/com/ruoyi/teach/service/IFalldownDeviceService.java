package com.ruoyi.teach.service;

import com.ruoyi.teach.domain.dto.bo.FalldownDeviceBo;
import com.ruoyi.teach.domain.dto.vo.FalldownDeviceVo;
import com.ruoyi.teach.domain.entity.FalldownDevice;

import java.util.List;

public interface IFalldownDeviceService {

    List<FalldownDeviceVo> findByConditions(
            String deviceCode,
            String model,
            String status,
            Integer pageNum,
            Integer pageSize
    );

    FalldownDeviceVo findById(Long id);

    int addFalldownDevice(FalldownDeviceBo bo);

    int updateFalldownDevice(FalldownDeviceBo bo);

    int deleteFalldownDevice(Long id);

    int deleteBatch(List<Long> ids);

    List<FalldownDevice> findForExport(FalldownDeviceBo query);
}
