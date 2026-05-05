package com.example.demo.controller;
import com.example.demo.service.AttendanceProcessorService;
import com.example.demo.dto.*;
import com.example.demo.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    // POST /api/od
//    @PostMapping("/od")
//    public ResponseEntity<?> submitOd(@RequestBody OdRequestDto dto) {
//        try {
//            attendanceService.submitOdRequest(dto);
//            return ResponseEntity.ok(Map.of("message", "OD request submitted successfully"));
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
//        }
//    }

    // PUT /api/request/approve/:id
//    @PutMapping("/request/approve/{id}")
//    public ResponseEntity<?> approveRequest(@PathVariable Integer id,   // Integer not Long
//                                            @RequestBody ApproveRequestDto dto) {
//        try {
//            String msg = attendanceService.approveRequest(id, dto);
//            return ResponseEntity.ok(Map.of("message", msg));
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
//        }
//    }

    // GET /api/attendance
    @GetMapping("/attendance")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(attendanceService.getAll());
    }

    // GET /api/attendance/employee/:id
    @GetMapping("/attendance/employee/{id}")
    public ResponseEntity<?> getByEmployee(@PathVariable String id) {
        return ResponseEntity.ok(attendanceService.getByEmployeeId(id));
    }

    // POST /api/attendance/employees
    @PostMapping("/attendance/employees")
    public ResponseEntity<?> getByEmployees(@RequestBody AttendanceFilterDto dto) {
        if (dto.getEmployeeIds() == null || dto.getEmployeeIds().isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error", "employeeIds are required"));
        return ResponseEntity.ok(attendanceService.getByEmployeeIds(dto.getEmployeeIds()));
    }

    // POST /api/attendance/employee/month
    @PostMapping("/attendance/employee/month")
    public ResponseEntity<?> getByEmployeeMonth(@RequestBody AttendanceFilterDto dto) {
        if (dto.getEmployeeIds() == null || dto.getMonth() == null)
            return ResponseEntity.badRequest().body(Map.of("error", "employeeIds and month are required"));
        return ResponseEntity.ok(attendanceService.getByEmployeeIdsAndMonth(dto.getEmployeeIds(), dto.getMonth()));
    }

    // POST /api/attendance/date
    @PostMapping("/attendance/date")
    public ResponseEntity<?> getByDate(@RequestBody AttendanceFilterDto dto) {
        if (dto.getDate() == null)
            return ResponseEntity.badRequest().body(Map.of("error", "Date is required"));
        if (dto.getEmployeeIds() != null && !dto.getEmployeeIds().isEmpty())
            return ResponseEntity.ok(attendanceService.getByDateAndEmployeeIds(dto.getDate(), dto.getEmployeeIds()));
        return ResponseEntity.ok(attendanceService.getByDate(dto.getDate()));
    }

    // POST /api/attendance/month
    @PostMapping("/attendance/month")
    public ResponseEntity<?> getByMonth(@RequestBody AttendanceFilterDto dto) {
        if (dto.getMonth() == null)
            return ResponseEntity.badRequest().body(Map.of("error", "Month is required"));
        if (dto.getEmployeeIds() != null && !dto.getEmployeeIds().isEmpty())
            return ResponseEntity.ok(attendanceService.getByEmployeeIdsAndMonth(dto.getEmployeeIds(), dto.getMonth()));
        return ResponseEntity.ok(attendanceService.getByMonth(dto.getMonth()));
    }

    @GetMapping("/attendance/summary")
    public ResponseEntity<?> getAllSummary() {
        return ResponseEntity.ok(attendanceService.getAllSummary());
    }

    @PostMapping("/attendance/summary/month")
    public ResponseEntity<?> getSummaryByMonth(@RequestBody AttendanceFilterDto dto) {

        if (dto.getMonth() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Month is required"));
        }

        return ResponseEntity.ok(
                attendanceService.getSummaryByMonth(dto.getMonth(), dto.getEmployeeIds())
        );
    }

    @PostMapping("/attendance/summary")
    public ResponseEntity<?> getSummaryByEmployeeIds(@RequestBody AttendanceFilterDto dto) {

        if (dto.getEmployeeIds() == null || dto.getEmployeeIds().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "employeeIds required"));
        }

        return ResponseEntity.ok(
                attendanceService.getSummaryByEmployeeIds(dto.getEmployeeIds())
        );
    }

    // POST /api/attendance/summary/date
    @PostMapping("/attendance/summary/date")
    public ResponseEntity<?> getSummaryByDate(@RequestBody AttendanceFilterDto dto) {
        if (dto.getDate() == null)
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Date is required (YYYY-MM-DD)"));
        return ResponseEntity.ok(
                attendanceService.getSummaryByDateV2(dto.getDate(), dto.getEmployeeIds())
        );
    }

    @PostMapping("/od")
    public ResponseEntity<?> applyOd(@RequestBody OdRequestDto dto) {

        return ResponseEntity.ok(
                attendanceService.applyOd(dto)
        );
    }

    @PutMapping("/od/approve")
    public ResponseEntity<?> approveOd(
            @RequestParam String employeeId,
            @RequestParam String date
    ) {
        return ResponseEntity.ok(
                attendanceService.approveOd(employeeId, date)
        );
    }
    @PutMapping("/od/reject")
    public ResponseEntity<?> rejectOd(
            @RequestParam String employeeId,
            @RequestParam String date
    ) {
        return ResponseEntity.ok(
                attendanceService.rejectOd(employeeId, date)
        );
    }
}