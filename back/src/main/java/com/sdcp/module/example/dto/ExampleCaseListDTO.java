package com.sdcp.module.example.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ExampleCaseListDTO {
    private Long id;
    private String title;
    private String industryTag;
    private String enterpriseName;
    private String coverImageUrl;
    private LocalDate publishDate;
}
