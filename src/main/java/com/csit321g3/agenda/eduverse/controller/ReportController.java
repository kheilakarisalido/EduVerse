package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.ReportResponse;
import com.csit321g3.agenda.eduverse.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Restricted to ADMINISTRATOR in SecurityConfig. */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /** period = week | month | semester */
    @GetMapping
    public ReportResponse getReport(@RequestParam(defaultValue = "week") String period) {
        return reportService.getReport(period);
    }
}
