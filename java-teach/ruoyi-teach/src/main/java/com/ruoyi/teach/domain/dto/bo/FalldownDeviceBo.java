package com.ruoyi.teach.domain.dto.bo;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.teach.domain.entity.FalldownDevice;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

/** 报警设备新增、修改和导出参数，沿用前端 PascalCase 字段。 */
@Data
@AutoMapper(target = FalldownDevice.class)
public class FalldownDeviceBo {
    @JsonProperty("Id")
    private Long id;
    @JsonProperty("DeviceCode")
    private String deviceCode;
    @JsonProperty("Status")
    private String status;
    @JsonProperty("Model")
    private String model;
    @JsonProperty("ContactPhones")
    @JsonAlias("DeviceName")
    private String contactPhones;
    @JsonProperty("Phone")
    private String phone;
    @JsonProperty("Flag")
    private String flag;
    @JsonProperty("Remark")
    private String remark;
}
