package com.example.demo.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.DateUtil;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AttendanceProcessorService {

    private record Punch(String type, LocalDateTime time) {}
    private record PunchGroup(String name, List<Punch> punches) {}

    public record SessionResult(
            String checkIn,
            String checkOut,
            int workedSec,
            String worked
    ) {}

    public record AttendanceRecord(
            String employeeId,
            String name,
            String date,
            String firstIn,
            String lastOut,
            String totalWorkHours,
            String totalBreakHours,
            List<SessionResult> sessions,
            String sourceDetail
    ) {}

    public List<AttendanceRecord> process(InputStream inputStream) throws Exception {
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        List<Row> rows = new ArrayList<>();
        for (Row row : sheet) {
            rows.add(row);
        }

        System.out.println("=== Total rows in sheet: " + rows.size());

        // Find header row
        int headerRowIndex = -1;
        for (int i = 0; i < rows.size(); i++) {
            for (Cell cell : rows.get(i)) {
                if (cell.getCellType() == CellType.STRING &&
                        cell.getStringCellValue().trim().equals("User ID")) {
                    headerRowIndex = i;
                    break;
                }
            }
            if (headerRowIndex != -1) break;
        }

        if (headerRowIndex == -1) {
            System.out.println("=== ERROR: Header row not found!");
            return Collections.emptyList();
        }

        System.out.println("=== Header found at row: " + headerRowIndex);

        // Build header map
        Row headerRow = rows.get(headerRowIndex);
        Map<String, Integer> headerMap = new HashMap<>();
        for (Cell cell : headerRow) {
            if (cell.getCellType() == CellType.STRING) {
                String key = cell.getStringCellValue()
                        .trim()
                        .replaceAll("\\s+", " ")
                        .replace("\n", " ");
                headerMap.put(key, cell.getColumnIndex());
            }
        }

        System.out.println("=== Detected columns:");
        headerMap.forEach((k, v) -> System.out.println("  [" + k + "] = col " + v));

        // Parse rows
        String currentDate = null;
        Map<String, Map<String, PunchGroup>> attendance = new LinkedHashMap<>();

        int skippedNoDate = 0, skippedNoEntrance = 0, skippedBadPunch = 0, accepted = 0;

        for (int i = headerRowIndex + 1; i < rows.size(); i++) {
            Row row = rows.get(i);

            // Get userId as string (may be numeric employee ID)
            String userId       = getCellString(row, headerMap.get("User ID"));
            String name         = getCellString(row, headerMap.get("Name"));
            String type         = getCellString(row, headerMap.get("I/O Type"));

            // Source detail
            String sourceDetail = "";
            if (headerMap.containsKey("Device/Source Detail")) {
                sourceDetail = getCellString(row, headerMap.get("Device/Source Detail"));
            } else if (headerMap.containsKey("Source Detail")) {
                sourceDetail = getCellString(row, headerMap.get("Source Detail"));
            }

            // Skip completely empty rows
            if (userId.isEmpty() && name.isEmpty()) {
                skippedNoDate++;
                continue;
            }

            // ── Detect date-only row ──────────────────────────────────────────
            // A date row has a numeric value in User ID col that is an Excel date
            // and no name/source, OR userId is a date string
            Integer userIdCol   = headerMap.get("User ID");
            Integer punchCol    = headerMap.get("Punch Time");

            // Check if userId cell is a date serial (whole number, no name)
            Cell userIdCell = row.getCell(userIdCol);
            if (userIdCell != null
                    && userIdCell.getCellType() == CellType.NUMERIC
                    && name.isEmpty()
                    && DateUtil.isCellDateFormatted(userIdCell)) {
                // This is a date row
                LocalDate ld = userIdCell.getLocalDateTimeCellValue().toLocalDate();
                currentDate = ld.format(DateTimeFormatter.ISO_LOCAL_DATE);
                System.out.println("=== Date row found: " + currentDate);
                continue;
            }

            // Also handle date as string dd/mm/yyyy
            if (userId.matches("\\d{1,2}/\\d{1,2}/\\d{4}")) {
                String[] parts = userId.split("/");
                String dd   = parts[0].length() == 1 ? "0" + parts[0] : parts[0];
                String mm   = parts[1].length() == 1 ? "0" + parts[1] : parts[1];
                String yyyy = parts[2];
                currentDate = yyyy + "-" + mm + "-" + dd;
                System.out.println("=== Date row found (string): " + currentDate);
                continue;
            }

            if (currentDate == null || userId.isEmpty()) {
                skippedNoDate++;
                continue;
            }

            // MAIN ENTRANCE filter
            if (sourceDetail.isEmpty() ||
                    !sourceDetail.toUpperCase().contains("MAIN ENTRANCE")) {
                skippedNoEntrance++;
                if (skippedNoEntrance <= 5) {
                    System.out.println("  SKIPPED (not MAIN ENTRANCE): source=[" + sourceDetail + "]");
                }
                continue;
            }

            // ── Parse punch time from Excel date serial ───────────────────────
            LocalDateTime punchTime;
            try {
                Cell punchCell = row.getCell(punchCol);
                if (punchCell != null && punchCell.getCellType() == CellType.NUMERIC) {
                    // Excel serial number — convert directly to LocalDateTime
                    punchTime = punchCell.getLocalDateTimeCellValue();
                } else {
                    // Fallback: string punch time
                    String punchRaw = getCellString(row, punchCol);
                    punchTime = LocalDateTime.parse(currentDate + "T" + punchRaw);
                }
            } catch (Exception e) {
                skippedBadPunch++;
                if (skippedBadPunch <= 5) {
                    System.out.println("  SKIPPED (bad punch time) row=" + i);
                }
                continue;
            }

            accepted++;
            attendance.computeIfAbsent(userId, k -> new LinkedHashMap<>());
            String finalCurrentDate = currentDate;
            String finalName = name;
            attendance.get(userId).computeIfAbsent(
                    currentDate,
                    k -> new PunchGroup(finalName, new ArrayList<>())
            );
            attendance.get(userId).get(currentDate).punches()
                    .add(new Punch(type, punchTime));
        }

        System.out.println("=== Row summary:");
        System.out.println("  Accepted punches   : " + accepted);
        System.out.println("  Skipped (no date)  : " + skippedNoDate);
        System.out.println("  Skipped (not MAIN) : " + skippedNoEntrance);
        System.out.println("  Skipped (bad punch): " + skippedBadPunch);

        workbook.close();

        // Build sessions
        List<AttendanceRecord> output = new ArrayList<>();

        for (String empId : attendance.keySet()) {
            List<String> sortedDates = new ArrayList<>(attendance.get(empId).keySet());
            Collections.sort(sortedDates);

            for (String date : sortedDates) {
                PunchGroup group    = attendance.get(empId).get(date);
                List<Punch> punches = new ArrayList<>(group.punches());
                punches.sort(Comparator.comparing(Punch::time));

                List<SessionResult> sessions = new ArrayList<>();
                long totalWorkSec  = 0;
                long totalBreakSec = 0;
                LocalDateTime currentIn = null;
                LocalDateTime lastOut   = null;

                for (Punch p : punches) {
                    if ("IN".equals(p.type())) {
                        if (lastOut != null) {
                            long breakSec = Duration.between(lastOut, p.time()).toSeconds();
                            if (breakSec >= 300) {
                                totalBreakSec += breakSec;
                            }
                        }
                        currentIn = p.time();
                    }

                    if ("OUT".equals(p.type()) && currentIn != null) {
                        long workedSec = Duration.between(currentIn, p.time()).toSeconds();
                        if (workedSec >= 60) {
                            sessions.add(new SessionResult(
                                    formatTime(currentIn),
                                    formatTime(p.time()),
                                    (int) workedSec,
                                    formatDuration(workedSec)
                            ));
                            totalWorkSec += workedSec;
                        }
                        lastOut   = p.time();
                        currentIn = null;
                    }
                }

                if (sessions.isEmpty()) continue;

                output.add(new AttendanceRecord(
                        empId,
                        group.name(),
                        date,
                        sessions.get(0).checkIn(),
                        sessions.get(sessions.size() - 1).checkOut(),
                        formatDuration(totalWorkSec),
                        formatDuration(totalBreakSec),
                        sessions,
                        "1 : MAIN ENTRANCE"
                ));
            }
        }

        output.sort(Comparator.comparing(AttendanceRecord::date)
                .thenComparing(AttendanceRecord::employeeId));

        System.out.println("=== Final records: " + output.size());
        return output;
    }

    // ── Get cell as plain string (never converts numeric to date) ─────────────
    private String getCellString(Row row, Integer colIndex) {
        if (colIndex == null || colIndex < 0) return "";
        Cell cell = row.getCell(colIndex);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                double val = cell.getNumericCellValue();
                yield val == Math.floor(val)
                        ? String.valueOf((long) val)
                        : String.valueOf(val);
            }
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue().trim();
                } catch (Exception e) {
                    yield String.valueOf((long) cell.getNumericCellValue());
                }
            }
            default -> "";
        };
    }

    private String formatDuration(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return h + "h " + m + "m " + s + "s";
    }

    private String formatTime(LocalDateTime dt) {
        return dt.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}