package com.example.demo.controller;

import com.example.demo.service.AttendanceProcessorService;
import com.example.demo.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AttendanceProcessController {

    private final AttendanceProcessorService processorService;
    private final AttendanceService attendanceService;

    // POST /api/process — upload XLS/XLSX file via postman

    @PostMapping("/process")
    public ResponseEntity<?> processAttendance(@RequestParam("file") MultipartFile file) {
        try {
            // call processor
            var records = processorService.process(file.getInputStream());

            // save to DB
            int total = attendanceService.saveProcessedAttendance(records);

            return ResponseEntity.ok(Map.of(
                    "message", "Processing completed",
                    "total", total
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }
}