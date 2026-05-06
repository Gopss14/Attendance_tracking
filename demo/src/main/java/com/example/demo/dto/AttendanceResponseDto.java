package com.example.demo.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "id",
        "date",
        "employeeId",
        "name",
        "firstIn",
        "lastOut",
        "sourceDetail",
        "totalBreakHours",
        "totalWorkHours",
        "sessions",
        "od"
})

@Data
public class AttendanceResponseDto {
    private Long id;
    private String employeeId;
    private String name;
    private String date;
    private String firstIn;
    private String lastOut;
    private String totalWorkHours;
    private String totalBreakHours;
    private String sourceDetail;
    private List<SessionDto> sessions;
    private List<Map<String, Object>> od;

}