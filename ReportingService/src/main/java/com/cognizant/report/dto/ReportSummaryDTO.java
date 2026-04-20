package com.cognizant.report.dto;

import com.cognizant.report.enums.ReportScope;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReportSummaryDTO {
    private Long reportId;
    private ReportScope scope;
    private LocalDateTime generatedDate;
    private String generatedByName;
    
    // ADD THESE THREE FIELDS
    private Long generatedByUserId; 
    private String generatedByRole;
    private String metrics; 
}
