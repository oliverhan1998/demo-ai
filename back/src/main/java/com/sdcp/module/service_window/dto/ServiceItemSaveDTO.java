package com.sdcp.module.service_window.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ServiceItemSaveDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private Long categoryId;
    private List<ServiceStepDTO> processSteps;
    private List<String> requiredDocuments;
    private List<Long> formFileIds;
}
