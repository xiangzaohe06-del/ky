package com.ruoyi.teach.domain.dto.bo;

import lombok.Data;

@Data
public class AttendanceRequest {
    private Long courseId;
    private String className;
    private String title;
    private Integer durationMinutes=10;
    private Integer lateAfterMinutes=5;
}
