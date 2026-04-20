package com.cognizant.report.controller;

import com.cognizant.report.dto.ReportRequestDTO;
import com.cognizant.report.dto.ReportSummaryDTO;
import com.cognizant.report.enums.ReportScope;
import com.cognizant.report.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate")
    public ResponseEntity<ReportSummaryDTO> generate(@RequestBody @Valid ReportRequestDTO request) {
        log.info("Request received to generate report for scope: {}", request.getScope());
        
        ReportSummaryDTO response = reportService.generateReport(request);
        
    
        return new ResponseEntity<ReportSummaryDTO>(response, HttpStatus.CREATED);
    }

    @GetMapping("/history")
    public ResponseEntity<List<ReportSummaryDTO>> getHistory(
            @RequestParam Long userId,
            @RequestParam(required = false) ReportScope scope,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate date) {
        
        List<ReportSummaryDTO> history = reportService.getReportHistory(userId, scope, date);
        return new ResponseEntity<List<ReportSummaryDTO>>(history, HttpStatus.OK);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        byte[] data = reportService.downloadReport(id);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.attachment().filename("Report_" + id + ".txt").build());
        
        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}
