package com.example.demo.repository;

import com.example.demo.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {

    Optional<Attendance> findByEmployeeIdAndDate(String employeeId, java.time.LocalDate date);

    @Query("SELECT a FROM Attendance a WHERE a.employeeId = :empId ORDER BY a.date")
    List<Attendance> findByEmployeeId(@Param("empId") String empId);

    @Query("SELECT a FROM Attendance a WHERE MONTH(a.date) = :month ORDER BY a.date, a.employeeId")
    List<Attendance> findByMonth(@Param("month") int month);

    @Query("SELECT a FROM Attendance a WHERE a.employeeId IN :ids ORDER BY a.date, a.employeeId")
    List<Attendance> findByEmployeeIds(@Param("ids") List<String> ids);

    @Query("SELECT a FROM Attendance a WHERE a.date = :date ORDER BY a.employeeId")
    List<Attendance> findByDate(@Param("date") java.time.LocalDate date);

    @Query("SELECT a FROM Attendance a WHERE a.employeeId IN :ids AND MONTH(a.date) = :month ORDER BY a.date, a.employeeId")
    List<Attendance> findByEmployeeIdsAndMonth(@Param("ids") List<String> ids, @Param("month") int month);

    @Query("SELECT a FROM Attendance a WHERE a.date = :date AND a.employeeId IN :ids ORDER BY a.employeeId")
    List<Attendance> findByDateAndEmployeeIds(@Param("date") java.time.LocalDate date, @Param("ids") List<String> ids);

    @Query("SELECT a FROM Attendance a ORDER BY a.date, a.employeeId")
    List<Attendance> findAllOrdered();

    @Query("SELECT a FROM Attendance a WHERE FUNCTION('MONTH', a.date) = :month ORDER BY a.date, a.employeeId")
    List<Attendance> findByMonth(@Param("month") Integer month);

    @Query("SELECT a FROM Attendance a WHERE FUNCTION('MONTH', a.date) = :month AND a.employeeId IN :ids ORDER BY a.date, a.employeeId")
    List<Attendance> findByMonthAndEmployeeIds(@Param("month") Integer month,
                                               @Param("ids") List<String> ids);


}