package com.mentormanagement.reportservice.controller;

import com.mentormanagement.reportservice.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    // GET /api/reports/mentor/{mentorId}?month=1&year=2025
    @GetMapping("/mentor/{mentorId}")
    public ResponseEntity<byte[]> getMentorMonthlyReport(
            @PathVariable Long mentorId,
            @RequestParam(defaultValue = "0") int month,
            @RequestParam(defaultValue = "0") int year) {
        try {
            int m = month == 0 ? LocalDateTime.now().getMonthValue() : month;
            int y = year == 0 ? LocalDateTime.now().getYear() : year;

            byte[] excelBytes = reportService.generateMentorMonthlyReport(mentorId, m, y);

            String filename = "mentor_" + mentorId + "_report_" + y + "_" + String.format("%02d", m) + ".xlsx";
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelBytes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
