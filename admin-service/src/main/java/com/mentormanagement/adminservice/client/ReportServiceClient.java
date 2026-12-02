package com.mentormanagement.adminservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "report-service")
public interface ReportServiceClient {

    @GetMapping("/api/reports/mentor/{mentorId}")
    org.springframework.http.ResponseEntity<byte[]> getMentorMonthlyReport(
            @PathVariable("mentorId") Long mentorId,
            @RequestParam("month") int month,
            @RequestParam("year") int year);
}
