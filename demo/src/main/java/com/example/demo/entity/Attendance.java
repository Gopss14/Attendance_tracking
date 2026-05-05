package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "attendance")
@Data
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "employeeId")
    private String employeeId;

    @Column(name = "name")
    private String name;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "firstIn")
    private LocalTime firstIn;

    @Column(name = "lastOut")
    private LocalTime lastOut;

    @Column(name = "totalWorkHours")
    private String totalWorkHours;

    @Column(name = "totalBreakHours")
    private String totalBreakHours;

    @Column(name = "sourceDetail")
    private String sourceDetail;

    @OneToMany(mappedBy = "attendance", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Session> sessions;
}