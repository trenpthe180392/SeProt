package com.inventory.pos.controller;

import com.inventory.pos.dto.ReportDTO;
import com.inventory.pos.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:5173")
public class ReportController {
    @Autowired
    private ReportService reportService;

    @GetMapping("/revenue")
    public ResponseEntity<ReportDTO> getRevenueReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        ReportDTO report = reportService.getRevenueReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }
}
