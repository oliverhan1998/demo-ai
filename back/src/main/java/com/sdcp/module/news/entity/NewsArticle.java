package com.sdcp.module.news.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_news_article")
public class NewsArticle extends BaseEntity {
    private String title;
    private String summary;
    private String content;
    private String category;
    private Long categoryId;
    private String coverImage;
    private LocalDate publishDate;
    private Boolean published;
}
