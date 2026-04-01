package com.sdcp.module.news.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

@Data
public class NewsSaveDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String summary;
    private String content;
    private String category;
    private Long categoryId;
    private String coverImage;
    private LocalDate publishDate;
    private Boolean published;
}
