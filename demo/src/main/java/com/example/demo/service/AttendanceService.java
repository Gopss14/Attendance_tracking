package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.AttendanceProcessorService.AttendanceRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepo;
    private final SessionRepository sessionRepo;
//    private final OdRequestRepository requestRepo;
    private final OdRequestRepository odRepo;

    // ── POST /api/process ─────────────────────────────────────────────────────

    @Transactional
    public int saveProcessedAttendance(List<AttendanceRecord> records) {
        for (AttendanceRecord r : records) {
            Attendance a = new Attendance();
            a.setEmployeeId(r.employeeId());
            a.setName(r.name());
            a.setDate(LocalDate.parse(r.date()));
            a.setFirstIn(LocalTime.parse(r.firstIn()));
            a.setLastOut(LocalTime.parse(r.lastOut()));
            a.setTotalWorkHours(r.totalWorkHours());
            a.setTotalBreakHours(r.totalBreakHours());
            a.setSourceDetail(r.sourceDetail());
            Attendance saved = attendanceRepo.save(a);

            for (var s : r.sessions()) {
                Session session = new Session();
                session.setAttendance(saved);
                session.setEmployeeId(saved.getEmployeeId());
                session.setCheckIn(LocalTime.parse(s.checkIn()));
                session.setCheckOut(LocalTime.parse(s.checkOut()));
                session.setWorkedSec(s.workedSec());
                session.setWorked(s.worked());
                session.setType("regular");
                session.setOdStatus("regular");
                sessionRepo.save(session);
            }
        }
        return records.size();
    }


    // ── GET /api/attendance ───────────────────────────────────────────────────

    public List<AttendanceResponseDto> getAll() {
        return mapToDto(attendanceRepo.findAll());
    }

    // ── GET /api/attendance/employee/:id ──────────────────────────────────────

    public List<AttendanceResponseDto> getByEmployeeId(String empId) {
        return mapToDto(attendanceRepo.findByEmployeeId(empId));
    }

    // ── POST /api/attendance/employees ────────────────────────────────────────

    public List<AttendanceResponseDto> getByEmployeeIds(List<String> ids) {
        return mapToDto(attendanceRepo.findByEmployeeIds(ids));
    }

    // ── POST /api/attendance/month ────────────────────────────────────────────

    public List<AttendanceResponseDto> getByMonth(int month) {
        return mapToDto(attendanceRepo.findByMonth(month));
    }

    // ── POST /api/attendance/date ─────────────────────────────────────────────

    public List<AttendanceResponseDto> getByDate(String date) {
        return mapToDto(attendanceRepo.findByDate(LocalDate.parse(date)));
    }

    // ── POST /api/attendance/employee/month ───────────────────────────────────

    public List<AttendanceResponseDto> getByEmployeeIdsAndMonth(List<String> ids, int month) {
        return mapToDto(attendanceRepo.findByEmployeeIdsAndMonth(ids, month));
    }

    // ── POST /api/attendance/date + employeeIds filter ────────────────────────

    public List<AttendanceResponseDto> getByDateAndEmployeeIds(String date, List<String> ids) {
        return mapToDto(attendanceRepo.findByDateAndEmployeeIds(LocalDate.parse(date), ids));
    }

    // ── Shared DTO mapper ─────────────────────────────────────────────────────

    private List<AttendanceResponseDto> mapToDto(List<Attendance> list) {

        return list.stream().map(a -> {

            AttendanceResponseDto dto = new AttendanceResponseDto();

            dto.setId(a.getId()); // ADD THIS
            dto.setEmployeeId(a.getEmployeeId());
            dto.setName(a.getName());
            dto.setDate(a.getDate().toString());
            dto.setFirstIn(a.getFirstIn().toString());
            dto.setLastOut(a.getLastOut().toString());
            dto.setTotalWorkHours(a.getTotalWorkHours());
            dto.setTotalBreakHours(a.getTotalBreakHours());
            dto.setSourceDetail(a.getSourceDetail());

            // Sessions
            dto.setSessions(
                    a.getSessions() == null ? List.of() :
                            a.getSessions().stream().map(s -> {
                                SessionDto sd = new SessionDto();
                                sd.setId(s.getId()); // ADD THIS
                                sd.setCheckIn(s.getCheckIn());
                                sd.setCheckOut(s.getCheckOut());
                                sd.setWorkedSec(s.getWorkedSec());
                                sd.setWorked(s.getWorked());
                                sd.setType(s.getType());
                                sd.setOdStatus(s.getOdStatus());
                                sd.setApprovedBy(s.getApprovedBy());
                                return sd;
                            }).toList()
            );
            //  NEW: Fetch OD from DB
            List<OdRequest> ods = odRepo.findByEmployeeIdAndDate(
                    a.getEmployeeId(),
                    a.getDate()
            );

            // Map OD to response
            List<Map<String, Object>> odList = ods.stream().map(o -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", o.getId()); //  ADD THIS
                map.put("startTime", o.getStartTime().toString());
                map.put("endTime", o.getEndTime().toString());
                map.put("type", o.getType());
                map.put("isApproved", o.getStatus().toLowerCase());
                return map;
            }).toList();

            // Only add if exists (important)
            if (!odList.isEmpty()) {
                dto.setOd(odList);
            }

            return dto;

        }).toList();
    }

    public List<Map<String, Object>> getAllSummary() {

        List<Attendance> data = attendanceRepo.findAllOrdered();

        return data.stream().map(a -> {
            Map<String, Object> map = new HashMap<>();

            map.put("employeeId", a.getEmployeeId());
            map.put("name", a.getName());
            map.put("date", a.getDate());
            map.put("firstIn", a.getFirstIn());
            map.put("lastOut", a.getLastOut());

            // convert "5h 30m 10s" → seconds
            map.put("totalWorkSeconds", convertToSeconds(a.getTotalWorkHours()));

            return map;
        }).toList();
    }

    private int convertToSeconds(String time) {
        if (time == null || time.isEmpty()) return 0;

        String[] parts = time.split(" ");
        int h = 0, m = 0, s = 0;

        for (String p : parts) {
            if (p.contains("h")) h = Integer.parseInt(p.replace("h", ""));
            if (p.contains("m")) m = Integer.parseInt(p.replace("m", ""));
            if (p.contains("s")) s = Integer.parseInt(p.replace("s", ""));
        }

        return h * 3600 + m * 60 + s;
    }

    public List<Map<String, Object>> getSummaryByMonth(Integer month, List<String> employeeIds) {

        List<Attendance> data;

        // Case 1: with employee filter
        if (employeeIds != null && !employeeIds.isEmpty()) {
            data = attendanceRepo.findByMonthAndEmployeeIds(month, employeeIds);
        } else {
            data = attendanceRepo.findByMonth(month);
        }

        return data.stream().map(a -> {
            Map<String, Object> map = new HashMap<>();

            map.put("employeeId", a.getEmployeeId());
            map.put("name", a.getName());
            map.put("date", a.getDate());
            map.put("firstIn", a.getFirstIn());
            map.put("lastOut", a.getLastOut());

            map.put("totalWorkSeconds", convertToSeconds(a.getTotalWorkHours()));

            return map;
        }).toList();
    }

    public List<Map<String, Object>> getSummaryByEmployeeIds(List<String> employeeIds) {

        if (employeeIds == null || employeeIds.isEmpty()) {
            throw new RuntimeException("employeeIds required");
        }

        List<Attendance> data = attendanceRepo.findByEmployeeIds(employeeIds);

        return data.stream().map(a -> {
            Map<String, Object> map = new HashMap<>();

            map.put("employeeId", a.getEmployeeId());
            map.put("name", a.getName());
            map.put("date", a.getDate());
            map.put("firstIn", a.getFirstIn());
            map.put("lastOut", a.getLastOut());

            map.put("totalWorkSeconds", convertToSeconds(a.getTotalWorkHours()));

            return map;
        }).toList();
    }

    public List<Map<String, Object>> getSummaryByDateV2(String date, List<String> employeeIds) {
        List<Attendance> data;

        if (employeeIds != null && !employeeIds.isEmpty()) {
            data = attendanceRepo.findByDateAndEmployeeIds(LocalDate.parse(date), employeeIds);
        } else {
            data = attendanceRepo.findByDate(LocalDate.parse(date));
        }

        return data.stream().map(a -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("employeeId", a.getEmployeeId());
            map.put("name", a.getName());
            map.put("date", a.getDate());
            map.put("firstIn", a.getFirstIn());
            map.put("lastOut", a.getLastOut());
            map.put("totalWorkSeconds", convertToSeconds(a.getTotalWorkHours()));
            return map;
        }).collect(Collectors.toList());
    }

    public String applyOd(OdRequestDto dto) {

        OdRequest od = new OdRequest();

        od.setEmployeeId(dto.getEmployeeId());
        od.setDate(LocalDate.parse(dto.getDate()));
        od.setStartTime(LocalTime.parse(dto.getStartTime()));
        od.setEndTime(LocalTime.parse(dto.getEndTime()));
        od.setType(dto.getType());

        od.setStatus("PENDING"); // default

        odRepo.save(od);

        return "OD request submitted";
    }

    public String approveOd(String employeeId, String date) {

        LocalDate localDate = LocalDate.parse(date);

        List<OdRequest> ods = odRepo.findByEmployeeIdAndDate(employeeId, localDate);

        if (ods.isEmpty()) {
            return "No OD found for employee " + employeeId + " on " + date;
        }

        for (OdRequest od : ods) {
            od.setStatus("APPROVED");
        }

        odRepo.saveAll(ods);

        return "OD approved for employee " + employeeId;
    }

    public String rejectOd(String employeeId, String date) {

        LocalDate localDate = LocalDate.parse(date);

        List<OdRequest> ods = odRepo.findByEmployeeIdAndDate(employeeId, localDate);

        if (ods.isEmpty()) {
            return "No OD found for employee " + employeeId + " on " + date;
        }

        for (OdRequest od : ods) {
            od.setStatus("REJECTED");
        }

        odRepo.saveAll(ods);

        return "OD rejected for employee " + employeeId;
    }
}