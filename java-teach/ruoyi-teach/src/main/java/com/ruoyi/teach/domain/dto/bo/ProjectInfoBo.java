package com.ruoyi.teach.domain.dto.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.teach.domain.entity.ProjectInfo;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 项目信息 BO（新增 / 修改接口入参，对应前端 PascalCase 字段）
 *
 * @author ruoyi
 */
@Data
@AutoMapper(target = ProjectInfo.class)
@ApiModel(value = "ProjectInfoBo", description = "项目信息业务对象")
public class ProjectInfoBo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @ApiModelProperty(value = "主键ID")
    @JsonProperty("Id")
    private Integer id;

    /** 项目名称 */
    @ApiModelProperty(value = "项目名称")
    @JsonProperty("PrjName")
    private String prjName;

    /** 项目编码 */
    @ApiModelProperty(value = "项目编码")
    @JsonProperty("PrjCode")
    private String prjCode;

    /** 项目类型 */
    @ApiModelProperty(value = "项目类型")
    @JsonProperty("PrjType")
    private Long prjType;

    /** 项目状态 */
    @ApiModelProperty(value = "项目状态")
    @JsonProperty("PrjStatus")
    private String prjStatus;

    /** 项目描述 */
    @ApiModelProperty(value = "项目描述")
    @JsonProperty("PrjDesc")
    private String prjDesc;

    /** 开始日期 */
    @ApiModelProperty(value = "开始日期")
    @JsonProperty("StartDate")
    @JsonFormat(pattern = "yyyy-MM-dd", lenient = com.fasterxml.jackson.annotation.OptBoolean.FALSE)
    private Date startDate;

    /** 结束日期 */
    @ApiModelProperty(value = "结束日期")
    @JsonProperty("EndDate")
    @JsonFormat(pattern = "yyyy-MM-dd", lenient = com.fasterxml.jackson.annotation.OptBoolean.FALSE)
    private Date endDate;

    /** 负责人 */
    @ApiModelProperty(value = "负责人")
    @JsonProperty("Manager")
    private String manager;

    @JsonProperty("LeaderId")
    private Long leaderId;

    @JsonProperty("Attachment")
    private String attachment;

    /** 金额 */
    @ApiModelProperty(value = "项目金额")
    @JsonProperty("Money")
    private BigDecimal money;

    /** 备注 */
    @ApiModelProperty(value = "备注")
    @JsonProperty("Remark")
    private String remark;

    /** 创建人 */
    @ApiModelProperty(value = "创建人")
    @JsonProperty("CreateBy")
    private String createBy;

    /** 更新人 */
    @ApiModelProperty(value = "更新人")
    @JsonProperty("UpdateBy")
    private String updateBy;

    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    @JsonProperty("CreateTime")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @ApiModelProperty(value = "更新时间")
    @JsonProperty("UpdateTime")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date updateTime;

    // ❌ 注意：不包含 deleteTime（软删除字段，不应暴露给前端）
}
