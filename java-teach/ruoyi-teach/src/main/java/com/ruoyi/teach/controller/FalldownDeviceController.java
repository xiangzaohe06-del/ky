package com.ruoyi.teach.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.TeachBaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.teach.domain.dto.bo.FalldownDeviceBo;
import com.ruoyi.teach.domain.dto.bo.ProjectInfoQuery;
import com.ruoyi.teach.domain.entity.FalldownDevice;
import com.ruoyi.teach.domain.entity.ProjectInfo;
import com.ruoyi.teach.service.IFalldownDeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/device/falldowndevice")
public class FalldownDeviceController extends TeachBaseController {

    private final IFalldownDeviceService falldownDeviceService;


    @GetMapping("/list")
    public AjaxResult list(
            @RequestParam(value = "DeviceCode", required = false) String deviceCode,
            @RequestParam(value = "Model", required = false) String model,
            @RequestParam(value = "Status", required = false) String status,
            @RequestParam(value = "pageNum", required = false) Integer pageNum,
            @RequestParam(value = "pageSize", required = false) Integer pageSize
    ) {
        startPage(pageNum, pageSize);
        return getPagedData(
                falldownDeviceService.findByConditions(deviceCode, model, status, pageNum, pageSize),
                pageNum,
                pageSize
        );
    }


    @GetMapping("/detail")
    public AjaxResult detail(
            @RequestParam(value = "Id") Long id
    ) {
        return success(falldownDeviceService.findById(id));
    }


    @PostMapping("/add")
    public AjaxResult add(
            @RequestBody FalldownDeviceBo bo
    ) {
        return success(falldownDeviceService.addFalldownDevice(bo));
    }

    // ==================== 导出 ====================
    @Log(title = "导出", businessType = BusinessType.EXPORT)

    @GetMapping("/export")
    public AjaxResult export(FalldownDeviceBo query)
    {
        List<FalldownDevice> list = falldownDeviceService.findForExport(query);
        ExcelUtil<FalldownDevice> util = new ExcelUtil<FalldownDevice>(FalldownDevice.class);
        // 写入服务器临时文件，返回带 data （文件名） 的 AjaxResult，供前端跳转 /common/download 下载
        AjaxResult ajax = util.exportExcel(list, "报警器");
        Object fileName = ajax.get("msg");

        //前端处理的是返回中的data
        ajax.put("data", fileName);
        return ajax;
    }


    @PostMapping("/update")
    public AjaxResult update(
            @RequestBody FalldownDeviceBo bo
    ) {
        return success(falldownDeviceService.updateFalldownDevice(bo));
    }

//    @PostMapping("/delete")
//    public AjaxResult delete(
//            @RequestBody Long id
//    ) {
//        return success(falldownDeviceService.deleteFalldownDevice(id));
//    }

    /**
     * payload 支持单个数值（如 3）或数组（如 [8,9]）
     * */

    @PostMapping("/delete")
    public AjaxResult delete(@RequestBody Object payload) {
        if (payload instanceof Number) {
            return toAjax(falldownDeviceService.deleteFalldownDevice(((Number) payload).longValue()));
        }
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) payload;
        return toAjax(falldownDeviceService.deleteBatch(ids));
    }

}
