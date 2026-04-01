package com.sdcp.module.banner.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.banner.dto.BannerDTO;
import com.sdcp.module.banner.dto.PartnerLogoDTO;
import com.sdcp.module.banner.entity.Banner;
import com.sdcp.module.banner.entity.PartnerLogo;
import com.sdcp.module.banner.repository.BannerMapper;
import com.sdcp.module.banner.repository.PartnerLogoMapper;
import com.sdcp.module.example.dto.ExampleCaseListDTO;
import com.sdcp.module.example.service.ExampleCaseService;
import com.sdcp.module.news.dto.NewsListDTO;
import com.sdcp.module.news.service.NewsService;
import com.sdcp.module.statistics.dto.StatisticsDTO;
import com.sdcp.module.statistics.entity.ComputingStatistics;
import com.sdcp.module.statistics.repository.ComputingStatisticsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "门户-首页")
@RestController
@RequestMapping("/api/portal/home")
@RequiredArgsConstructor
public class PortalHomeController {

    private final BannerMapper bannerMapper;
    private final PartnerLogoMapper partnerLogoMapper;
    private final ComputingStatisticsMapper statisticsMapper;
    private final NewsService newsService;
    private final ExampleCaseService exampleCaseService;

    @ApiOperation("获取轮播图")
    @GetMapping("/banners")
    public R<List<BannerDTO>> banners() {
        List<Banner> banners = bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>()
                        .eq(Banner::getDataStatus, 0)
                        .orderByAsc(Banner::getSortOrder));
        List<BannerDTO> list = banners.stream().map(b -> {
            BannerDTO dto = new BannerDTO();
            dto.setId(b.getId());
            dto.setTitle(b.getTitle());
            dto.setImageFileId(b.getImageFileId());
            dto.setImageUrl("/api/file/download/" + b.getImageFileId());
            dto.setLinkUrl(b.getLinkUrl());
            dto.setSortOrder(b.getSortOrder());
            return dto;
        }).collect(Collectors.toList());
        return R.ok(list);
    }

    @ApiOperation("获取统计数据")
    @GetMapping("/statistics")
    public R<List<StatisticsDTO>> statistics() {
        List<ComputingStatistics> stats = statisticsMapper.selectList(
                new LambdaQueryWrapper<ComputingStatistics>()
                        .orderByAsc(ComputingStatistics::getSortOrder));
        List<StatisticsDTO> list = stats.stream().map(s -> {
            StatisticsDTO dto = new StatisticsDTO();
            dto.setId(s.getId());
            dto.setStatKey(s.getStatKey());
            dto.setStatValue(s.getStatValue());
            dto.setStatUnit(s.getStatUnit());
            dto.setStatLabel(s.getStatLabel());
            dto.setSortOrder(s.getSortOrder());
            return dto;
        }).collect(Collectors.toList());
        return R.ok(list);
    }

    @ApiOperation("获取最新新闻")
    @GetMapping("/news")
    public R<List<NewsListDTO>> news(@RequestParam(defaultValue = "6") int limit) {
        return R.ok(newsService.getLatestNews(limit));
    }

    @ApiOperation("获取合作伙伴")
    @GetMapping("/partners")
    public R<List<PartnerLogoDTO>> partners() {
        List<PartnerLogo> logos = partnerLogoMapper.selectList(
                new LambdaQueryWrapper<PartnerLogo>()
                        .eq(PartnerLogo::getDataStatus, 0)
                        .orderByAsc(PartnerLogo::getSortOrder));
        List<PartnerLogoDTO> list = logos.stream().map(l -> {
            PartnerLogoDTO dto = new PartnerLogoDTO();
            dto.setId(l.getId());
            dto.setPartnerName(l.getPartnerName());
            dto.setLogoFileId(l.getLogoFileId());
            dto.setLogoUrl("/api/file/download/" + l.getLogoFileId());
            dto.setWebsite(l.getWebsite());
            dto.setSortOrder(l.getSortOrder());
            return dto;
        }).collect(Collectors.toList());
        return R.ok(list);
    }

    @ApiOperation("获取优秀案例")
    @GetMapping("/cases")
    public R<List<ExampleCaseListDTO>> cases(@RequestParam(defaultValue = "4") int limit) {
        return R.ok(exampleCaseService.getLatestCases(limit));
    }
}
