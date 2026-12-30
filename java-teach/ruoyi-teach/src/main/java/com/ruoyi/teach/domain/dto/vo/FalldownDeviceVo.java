package com.ruoyi.teach.domain.dto.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Date;

/** 报警设备详情和列表，字段名与现有 Vue 页面一致。 */
@Data
public class FalldownDeviceVo {
    @JsonProperty("Id")
    private Long id;
    @JsonProperty("DeviceCode")
    private String deviceCode;
    @JsonProperty("Status")
    private String status;
    @JsonProperty("Model")
    private String model;
    @JsonProperty("ContactPhones")
    private String contactPhones;
    @JsonProperty("Phone")
    private String phone;
    @JsonProperty("Flag")
    private String flag;
    @JsonProperty("CreateBy")
    private String createBy;
    @JsonProperty("UpdateBy")
    private String updateBy;
    @JsonProperty("Remark")
    private String remark;
    @JsonProperty("CreateTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonProperty("UpdateTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
