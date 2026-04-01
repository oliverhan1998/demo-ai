package com.sdcp.module.policy.dto;

import com.sdcp.module.file.dto.AttachmentDTO;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class PolicyDetailDTO {
    private Long id;
    private String title;
    private String docNo;
    private String issuedBy;
    private Long categoryId;
    private String categoryName;
    private String content;
    private LocalDate publishDate;
    private List<AttachmentDTO> attachments;
}
