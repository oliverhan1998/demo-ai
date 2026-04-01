package com.sdcp.module.policy.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PolicyListDTO {
    private Long id;
    private String title;
    private String docNo;
    private String issuedBy;
    private Long categoryId;
    private String categoryName;
    private LocalDate publishDate;
}
