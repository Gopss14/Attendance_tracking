package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "sessions")
@Data
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attendanceId")
    @JsonIgnore
    private Attendance attendance;

    @Column(name = "employeeId")
    private String employeeId;       // varchar(20) in DB

    @Column(name = "checkIn")
    private LocalTime checkIn;       // time in DB

    @Column(name = "checkOut")
    private LocalTime checkOut;      // time in DB

    @Column(name = "workedSec")
    private Integer workedSec;       // int in DB

    @Column(name = "worked")
    private String worked;

    @Column(name = "type")
    private String type;

    @Column(name = "odStatus")
    private String odStatus;

    @Column(name = "approvedBy")
    private String approvedBy;

    @Column(name = "createdAt", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updatedAt", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}