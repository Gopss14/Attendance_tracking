package com.example.demo.dto;

import lombok.Data;
import java.util.List;

@Data
public class AttendanceFilterDto {
    private String date;
    private Integer month;
    private List<String> employeeIds;
}