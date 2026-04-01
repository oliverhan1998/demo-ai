package com.sdcp.module.example.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ExampleCaseDetailDTO {
    private Long id;
    private String title;
    private String industryTag;
    private String enterpriseName;
    private String coverImage;
    private String coverImageUrl;
    private String content;
    private String outcomes;
    private LocalDate publishDate;
}
