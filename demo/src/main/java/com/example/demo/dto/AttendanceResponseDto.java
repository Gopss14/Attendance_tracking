package com.example.demo.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class AttendanceResponseDto {
    private String employeeId;
    private String name;
    private String date;
    private String firstIn;
    private String lastOut;
    private String totalWorkHours;
    private String totalBreakHours;
    private String sourceDetail;
    private List<SessionDto> sessions;
    //private List<OdRequestDto> od;
    private List<Map<String, Object>> od;

}