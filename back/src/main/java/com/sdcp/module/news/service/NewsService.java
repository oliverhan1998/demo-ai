package com.sdcp.module.news.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.module.news.dto.NewsDetailDTO;
import com.sdcp.module.news.dto.NewsListDTO;
import com.sdcp.module.news.dto.NewsSaveDTO;
import com.sdcp.module.news.entity.NewsArticle;
import com.sdcp.module.news.repository.NewsArticleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsArticleMapper newsArticleMapper;

    public List<NewsListDTO> getLatestNews(int limit) {
        List<NewsArticle> articles = newsArticleMapper.selectList(
                new LambdaQueryWrapper<NewsArticle>()
                        .eq(NewsArticle::getPublished, true)
                        .eq(NewsArticle::getCategory, "news")
                        .eq(NewsArticle::getDataStatus, 0)
                        .orderByDesc(NewsArticle::getPublishDate)
                        .last("LIMIT " + limit));
        return articles.stream().map(this::toListDTO).collect(Collectors.toList());
    }

    public PageResult<NewsListDTO> listByCategory(String category, int pageNum, int pageSize, Long categoryId, String keyword) {
        Page<NewsArticle> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<NewsArticle> wrapper = new LambdaQueryWrapper<NewsArticle>()
                .eq(NewsArticle::getCategory, category)
                .eq(NewsArticle::getPublished, true)
                .eq(NewsArticle::getDataStatus, 0);
        if (categoryId != null) {
            wrapper.eq(NewsArticle::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(NewsArticle::getTitle, keyword).or().like(NewsArticle::getSummary, keyword));
        }
        wrapper.orderByDesc(NewsArticle::getPublishDate);
        Page<NewsArticle> result = newsArticleMapper.selectPage(page, wrapper);
        List<NewsListDTO> records = result.getRecords().stream()
                .map(this::toListDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public PageResult<NewsListDTO> listForAdmin(String category, int pageNum, int pageSize, String keyword, Boolean published) {
        Page<NewsArticle> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<NewsArticle> wrapper = new LambdaQueryWrapper<NewsArticle>()
                .eq(NewsArticle::getDataStatus, 0);
        if (StringUtils.hasText(category)) {
            wrapper.eq(NewsArticle::getCategory, category);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(NewsArticle::getTitle, keyword);
        }
        if (published != null) {
            wrapper.eq(NewsArticle::getPublished, published);
        }
        wrapper.orderByDesc(NewsArticle::getPublishDate);
        Page<NewsArticle> result = newsArticleMapper.selectPage(page, wrapper);
        List<NewsListDTO> records = result.getRecords().stream()
                .map(this::toListDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public NewsDetailDTO getDetail(Long id) {
        NewsArticle article = newsArticleMapper.selectById(id);
        if (article == null || article.getDataStatus() == 2) return null;
        return toDetailDTO(article);
    }

    public NewsDetailDTO save(NewsSaveDTO dto) {
        NewsArticle article = new NewsArticle();
        copyFromSaveDTO(article, dto);
        newsArticleMapper.insert(article);
        return toDetailDTO(article);
    }

    public NewsDetailDTO update(Long id, NewsSaveDTO dto) {
        NewsArticle article = newsArticleMapper.selectById(id);
        if (article == null) return null;
        copyFromSaveDTO(article, dto);
        newsArticleMapper.updateById(article);
        return toDetailDTO(article);
    }

    public void publish(Long id, boolean published) {
        NewsArticle article = newsArticleMapper.selectById(id);
        if (article != null) {
            article.setPublished(published);
            newsArticleMapper.updateById(article);
        }
    }

    public void delete(Long id) {
        newsArticleMapper.deleteById(id);
    }

    private void copyFromSaveDTO(NewsArticle article, NewsSaveDTO dto) {
        article.setTitle(dto.getTitle());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setCategory(dto.getCategory() != null ? dto.getCategory() : "news");
        article.setCategoryId(dto.getCategoryId());
        article.setCoverImage(dto.getCoverImage());
        article.setPublishDate(dto.getPublishDate());
        article.setPublished(dto.getPublished() != null ? dto.getPublished() : false);
    }

    private NewsListDTO toListDTO(NewsArticle a) {
        NewsListDTO dto = new NewsListDTO();
        dto.setId(a.getId());
        dto.setTitle(a.getTitle());
        dto.setSummary(a.getSummary());
        dto.setCategory(a.getCategory());
        dto.setCoverImage(a.getCoverImage());
        dto.setPublishDate(a.getPublishDate());
        return dto;
    }

    private NewsDetailDTO toDetailDTO(NewsArticle a) {
        NewsDetailDTO dto = new NewsDetailDTO();
        dto.setId(a.getId());
        dto.setTitle(a.getTitle());
        dto.setSummary(a.getSummary());
        dto.setContent(a.getContent());
        dto.setCategory(a.getCategory());
        dto.setCategoryId(a.getCategoryId());
        dto.setCoverImage(a.getCoverImage());
        dto.setPublishDate(a.getPublishDate());
        dto.setPublished(a.getPublished());
        return dto;
    }
}
