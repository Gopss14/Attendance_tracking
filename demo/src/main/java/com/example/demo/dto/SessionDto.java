package com.example.demo.dto;

import lombok.Data;
import java.time.LocalTime;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
@JsonPropertyOrder({
        "id",
        "checkIn",
        "checkOut",
        "type",
        "odStatus",
        "worked",
        "workedSec",
        "approvedBy"
})
@Data
public class SessionDto {
    private Long id;
    private LocalTime checkIn;
    private LocalTime checkOut;
    private Integer workedSec;
    private String worked;
    private String type;
    private String odStatus;
    private String approvedBy;
}