package com.example.demo.repository;

import com.example.demo.entity.OdRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface OdRequestRepository extends JpaRepository<OdRequest, Integer> {

    // Get OD by date (all employees)
    List<OdRequest> findByDate(LocalDate date);

    // Get OD by employee + date
    List<OdRequest> findByEmployeeIdAndDate(String employeeId, LocalDate date);

    // Get OD for month (between dates)
    List<OdRequest> findByEmployeeIdAndDateBetween(
            String employeeId,
            LocalDate start,
            LocalDate end
    );
}

