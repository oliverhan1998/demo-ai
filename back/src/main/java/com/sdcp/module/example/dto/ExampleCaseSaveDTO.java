package com.sdcp.module.example.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

@Data
public class ExampleCaseSaveDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String industryTag;
    private String enterpriseName;
    private Long coverImage;
    private String content;
    private String outcomes;
    private LocalDate publishDate;
}
