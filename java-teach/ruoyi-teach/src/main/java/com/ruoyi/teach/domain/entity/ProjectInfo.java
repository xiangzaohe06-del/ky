package com.ruoyi.teach.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.teach.domain.dto.vo.ProjectInfoVo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 注意实体类转换目标类@AutoMapper(target = ProjectInfoVo.class)
 * */
@Data
@AutoMapper(target = ProjectInfoVo.class)
public class ProjectInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 序号 */
    @Excel(name = "序号")
    private Integer id;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String prjName;

    /** 项目编号 */
    @Excel(name = "项目编号")
    private String prjCode;

    /** 科研类别 */
    @Excel(name = "项目类别", readConverterExp = "1=国家级,2=省部级,3=横向,4=校级,5=其他")
    private Long prjType;

    /** 进行中、已结题、延期或终止 */
    @Excel(name = "项目状态")
    private String prjStatus;

    /** 项目描述 */
    @Excel(name = "项目描述")
    private String prjDesc;

    /** 开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始日期", dateFormat = "yyyy-MM-dd")
    private Date startDate;

    /** 结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结束日期", dateFormat = "yyyy-MM-dd")
    private Date endDate;

    /** 项目经理 */
    @Excel(name = "项目经理")
    private String manager;

    private Long leaderId;

    private String attachment;

    /** 项目金额 */
    @Excel(name = "预算（元）")
    private BigDecimal money;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 创建人 */
    @Excel(name = "创建人")
    private String createBy;

    /** 更新人 */
    @Excel(name = "更新人")
    private String updateBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 软删除时间，不暴露给前端，也不导出 Excel */
    private Date deleteTime;
}
