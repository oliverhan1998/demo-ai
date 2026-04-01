package com.sdcp.module.news.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class NewsListDTO {
    private Long id;
    private String title;
    private String summary;
    private String category;
    private String coverImage;
    private LocalDate publishDate;
}
