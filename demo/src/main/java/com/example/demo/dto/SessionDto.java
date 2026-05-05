package com.example.demo.dto;

import lombok.Data;
import java.time.LocalTime;

@Data
public class SessionDto {
    private LocalTime checkIn;
    private LocalTime checkOut;
    private Integer workedSec;
    private String worked;
    private String type;
    private String odStatus;
    private String approvedBy;
}