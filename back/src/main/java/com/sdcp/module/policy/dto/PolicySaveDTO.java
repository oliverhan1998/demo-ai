package com.sdcp.module.policy.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;

@Data
public class PolicySaveDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String docNo;
    private String issuedBy;
    private Long categoryId;
    private String content;
    private LocalDate publishDate;
    private List<Long> attachmentFileIds;
}
