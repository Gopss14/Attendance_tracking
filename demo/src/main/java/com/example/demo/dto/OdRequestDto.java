package com.example.demo.dto;

import lombok.Data;

@Data
public class OdRequestDto {

    private String employeeId;
    private String date;
    private String startTime;
    private String endTime;
    private String type;
}