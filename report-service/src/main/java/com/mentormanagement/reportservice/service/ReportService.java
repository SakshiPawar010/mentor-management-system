package com.mentormanagement.reportservice.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Value("${session.service.url}")
    private String sessionServiceUrl;

    @Value("${feedback.service.url}")
    private String feedbackServiceUrl;

    @Value("${rating.service.url}")
    private String ratingServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public byte[] generateMentorMonthlyReport(Long mentorId, int month, int year) throws Exception {
        // Fetch sessions for this mentor
        List<Map<String, Object>> allSessions = restTemplate.exchange(
            sessionServiceUrl + "/api/sessions/mentor/" + mentorId,
            HttpMethod.GET, null,
            new ParameterizedTypeReference<List<Map<String, Object>>>() {}
        ).getBody();

        // Filter by month and year
        List<Map<String, Object>> sessions = allSessions.stream()
            .filter(s -> {
                String startTime = s.get("startTime") != null ? s.get("startTime").toString() : "";
                return startTime.startsWith(year + "-" + String.format("%02d", month));
            })
            .collect(Collectors.toList());

        // Fetch average rating
        double avgRating = 0.0;
        try {
            Map<String, Object> ratingData = restTemplate.exchange(
                ratingServiceUrl + "/api/ratings/mentor/" + mentorId + "/average",
                HttpMethod.GET, null,
                new ParameterizedTypeReference<Map<String, Object>>() {}
            ).getBody();
            avgRating = Double.parseDouble(ratingData.getOrDefault("averageRating", "0.0").toString());
        } catch (Exception ignored) {}

        return buildExcel(mentorId, month, year, sessions, avgRating);
    }

    private byte[] buildExcel(Long mentorId, int month, int year,
                               List<Map<String, Object>> sessions, double avgRating) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Monthly Report");
            sheet.setColumnWidth(0, 5000);
            sheet.setColumnWidth(1, 8000);
            sheet.setColumnWidth(2, 6000);
            sheet.setColumnWidth(3, 6000);
            sheet.setColumnWidth(4, 5000);

            // Title style
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Mentor Monthly Report - " + Month.of(month).name() + " " + year);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            // Summary rows
            Row mentorRow = sheet.createRow(2);
            mentorRow.createCell(0).setCellValue("Mentor ID:");
            mentorRow.createCell(1).setCellValue(mentorId);

            Row totalRow = sheet.createRow(3);
            totalRow.createCell(0).setCellValue("Total Sessions:");
            totalRow.createCell(1).setCellValue(sessions.size());

            long completed = sessions.stream()
                .filter(s -> "COMPLETED".equals(s.get("status"))).count();
            long missed = sessions.stream()
                .filter(s -> "MISSED".equals(s.get("status"))).count();
            long cancelled = sessions.stream()
                .filter(s -> "CANCELLED".equals(s.get("status"))).count();

            sheet.createRow(4).createCell(0).setCellValue("Completed:");
            sheet.getRow(4).createCell(1).setCellValue(completed);
            sheet.createRow(5).createCell(0).setCellValue("Missed:");
            sheet.getRow(5).createCell(1).setCellValue(missed);
            sheet.createRow(6).createCell(0).setCellValue("Cancelled:");
            sheet.getRow(6).createCell(1).setCellValue(cancelled);
            sheet.createRow(7).createCell(0).setCellValue("Average Rating:");
            sheet.getRow(7).createCell(1).setCellValue(avgRating);

            // Session table header
            Row header = sheet.createRow(9);
            String[] cols = {"Session ID", "Subject", "Start Time", "End Time", "Status"};
            for (int i = 0; i < cols.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(headerStyle);
            }

            // Session rows
            int rowNum = 10;
            for (Map<String, Object> s : sessions) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(s.getOrDefault("id", "").toString());
                row.createCell(1).setCellValue(s.getOrDefault("subject", "").toString());
                row.createCell(2).setCellValue(s.getOrDefault("startTime", "").toString());
                row.createCell(3).setCellValue(s.getOrDefault("endTime", "").toString());
                row.createCell(4).setCellValue(s.getOrDefault("status", "").toString());
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }
}
