package com.sdcp.module.banner.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.banner.dto.BannerDTO;
import com.sdcp.module.banner.dto.BannerSaveDTO;
import com.sdcp.module.banner.entity.Banner;
import com.sdcp.module.banner.repository.BannerMapper;
import com.sdcp.security.RequireAdmin;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "管理端-轮播图管理")
@RestController
@RequestMapping("/api/admin/banner")
@RequireAdmin
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerMapper bannerMapper;

    @ApiOperation("轮播图列表")
    @GetMapping("/list")
    public R<List<BannerDTO>> list() {
        List<Banner> banners = bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>()
                        .eq(Banner::getDataStatus, 0)
                        .orderByAsc(Banner::getSortOrder));
        return R.ok(banners.stream().map(this::toDTO).collect(Collectors.toList()));
    }

    @ApiOperation("新增轮播图")
    @PostMapping
    public R<BannerDTO> create(@Validated @RequestBody BannerSaveDTO dto) {
        Banner banner = new Banner();
        banner.setTitle(dto.getTitle());
        banner.setImageFileId(dto.getImageFileId());
        banner.setLinkUrl(dto.getLinkUrl());
        banner.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        bannerMapper.insert(banner);
        return R.ok(toDTO(banner));
    }

    @ApiOperation("编辑轮播图")
    @PutMapping("/{id}")
    public R<BannerDTO> update(@PathVariable Long id, @Validated @RequestBody BannerSaveDTO dto) {
        Banner banner = bannerMapper.selectById(id);
        if (banner != null) {
            banner.setTitle(dto.getTitle());
            banner.setImageFileId(dto.getImageFileId());
            banner.setLinkUrl(dto.getLinkUrl());
            banner.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : banner.getSortOrder());
            bannerMapper.updateById(banner);
            return R.ok(toDTO(banner));
        }
        return R.fail("轮播图不存在");
    }

    @ApiOperation("删除轮播图")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return R.ok();
    }

    private BannerDTO toDTO(Banner b) {
        BannerDTO dto = new BannerDTO();
        dto.setId(b.getId());
        dto.setTitle(b.getTitle());
        dto.setImageFileId(b.getImageFileId());
        dto.setImageUrl("/api/file/download/" + b.getImageFileId());
        dto.setLinkUrl(b.getLinkUrl());
        dto.setSortOrder(b.getSortOrder());
        return dto;
    }
}
