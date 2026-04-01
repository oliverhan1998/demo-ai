package com.sdcp.module.news.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdcp.module.news.entity.NewsArticle;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NewsArticleMapper extends BaseMapper<NewsArticle> {
}
