package com.ruoyi.teach.domain.entity;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.teach.domain.dto.vo.FalldownDeviceVo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

@Data
@AutoMapper(target = FalldownDeviceVo.class)
public class FalldownDevice {

    /** 主键 */
    @JsonProperty("Id")
    @Excel(name = "序号")
    private Long id;

    /** 设备编号 */
    @JsonProperty("DeviceCode")
    @Excel(name = "设备编号")
    private String deviceCode;

    /** 状态（建议配合字典转换，如 @Excel(name = "状态", readConverterExp = "0=正常,1=停用")） */
    @JsonProperty("Status")
    @Excel(name = "状态")
    private String status;

    /** 设备型号 */
    @JsonProperty("Model")
    @Excel(name = "设备型号")
    private String model;

    /** 设备名称（原字段名为 contactPhones，若确实是联系电话请改名或调整注解） */
    @JsonProperty("DeviceName")
    @Excel(name = "设备名称")
    private String contactPhones;

    /** 联系电话 */
    @JsonProperty("Phone")
    @Excel(name = "联系电话")
    private String phone;

    /** 标志（建议明确业务含义，如 @Excel(name = "标志", readConverterExp = "0=否,1=是")） */
    @JsonProperty("Flag")
    @Excel(name = "标志")
    private String flag;

    /** 创建人 */
    @JsonProperty("CreateBy")
    @Excel(name = "创建人")
    private String createBy;

    /** 更新人 */
    @JsonProperty("UpdateBy")
    @Excel(name = "更新人")
    private String updateBy;

    /** 备注 */
    @JsonProperty("Remark")
    @Excel(name = "备注")
    private String remark;

    /** 创建时间 */
    @JsonProperty("CreateTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonProperty("UpdateTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 软删除时间，不暴露给前端，也不导出 Excel */
    @JsonProperty("DeleteTime")
    private Date deleteTime;
}