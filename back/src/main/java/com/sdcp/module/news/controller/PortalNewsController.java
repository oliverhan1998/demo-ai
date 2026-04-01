package com.sdcp.module.news.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.news.dto.NewsDetailDTO;
import com.sdcp.module.news.dto.NewsListDTO;
import com.sdcp.module.news.service.NewsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "门户-行业资讯")
@RestController
@RequestMapping("/api/portal/industry-info")
@RequiredArgsConstructor
public class PortalNewsController {

    private final NewsService newsService;

    @ApiOperation("资讯列表")
    @GetMapping("/list")
    public R<PageResult<NewsListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return R.ok(newsService.listByCategory("industry", pageNum, pageSize, categoryId, keyword));
    }

    @ApiOperation("资讯详情")
    @GetMapping("/{id}")
    public R<NewsDetailDTO> detail(@PathVariable Long id) {
        return R.ok(newsService.getDetail(id));
    }
}
