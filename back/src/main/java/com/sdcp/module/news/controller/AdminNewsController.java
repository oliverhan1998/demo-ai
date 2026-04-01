package com.sdcp.module.news.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.news.dto.NewsDetailDTO;
import com.sdcp.module.news.dto.NewsListDTO;
import com.sdcp.module.news.dto.NewsSaveDTO;
import com.sdcp.module.news.service.NewsService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "管理端-新闻管理")
@RestController
@RequestMapping("/api/admin/news")
@RequireAdmin
@RequiredArgsConstructor
public class AdminNewsController {

    private final NewsService newsService;

    @ApiOperation("新闻列表")
    @GetMapping("/list")
    public R<PageResult<NewsListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean published) {
        return R.ok(newsService.listForAdmin(category, pageNum, pageSize, keyword, published));
    }

    @ApiOperation("新增新闻")
    @PostMapping
    public R<NewsDetailDTO> create(@Validated @RequestBody NewsSaveDTO dto) {
        return R.ok(newsService.save(dto));
    }

    @ApiOperation("编辑新闻")
    @PutMapping("/{id}")
    public R<NewsDetailDTO> update(@PathVariable Long id, @Validated @RequestBody NewsSaveDTO dto) {
        return R.ok(newsService.update(id, dto));
    }

    @ApiOperation("删除新闻")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        newsService.delete(id);
        return R.ok();
    }

    @ApiOperation("发布/撤回")
    @PutMapping("/{id}/publish")
    public R<Void> publish(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        newsService.publish(id, body.getOrDefault("published", false));
        return R.ok();
    }
}
