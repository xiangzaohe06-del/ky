package com.ruoyi.teach.domain.dto.bo;

import lombok.Data;

@Data
public class ProjectInfoQuery {
    private String prjCode;
    private String prjName;
    private String prjStatus;
    private String prjType;
    private String sortBy = "createTime";
    private String sortOrder = "desc";
}
