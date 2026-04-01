package com.sdcp.module.service_window.dto;

import com.sdcp.module.file.dto.AttachmentDTO;
import lombok.Data;
import java.util.List;

@Data
public class ServiceItemDetailDTO {
    private Long id;
    private String title;
    private Long categoryId;
    private String categoryName;
    private List<ServiceStepDTO> processSteps;
    private List<String> requiredDocuments;
    private List<AttachmentDTO> downloadableForms;
}
