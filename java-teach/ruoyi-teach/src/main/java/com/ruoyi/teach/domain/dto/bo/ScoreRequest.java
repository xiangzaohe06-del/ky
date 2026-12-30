package com.ruoyi.teach.domain.dto.bo;

import lombok.Data;
import java.math.BigDecimal;

/** 仅接收录入字段；总评、学期和审计字段均由服务器生成。 */
@Data
public class ScoreRequest {
    private Long studentId;
    private Long courseId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal usualWeight = new BigDecimal("30");
    private String remark;
}
