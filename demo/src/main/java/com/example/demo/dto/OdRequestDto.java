package com.example.demo.dto;

import lombok.Data;

@Data
public class OdRequestDto {

    private String employeeId;
    private String date;       // "2026-02-13"
    private String startTime;  // "16:00:00"
    private String endTime;    // "20:00:00"
    private String type;       // WTF
}