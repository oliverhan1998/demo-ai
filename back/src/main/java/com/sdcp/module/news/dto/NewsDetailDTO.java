package com.sdcp.module.news.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class NewsDetailDTO {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String category;
    private Long categoryId;
    private String coverImage;
    private LocalDate publishDate;
    private Boolean published;
}
