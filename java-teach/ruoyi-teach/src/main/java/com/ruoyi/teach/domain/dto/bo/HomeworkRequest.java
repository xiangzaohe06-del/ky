package com.ruoyi.teach.domain.dto.bo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class HomeworkRequest {
    private Long courseId;
    private String className;
    private String title;
    private String description;
    private String dueAt;
    private Boolean allowLate=false;
    private BigDecimal maxScore=new BigDecimal("100");
    private List<String> attachments=new ArrayList<>();
}
