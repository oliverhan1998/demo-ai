package com.sdcp.module.favorite.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.favorite.dto.FavoriteRequest;
import com.sdcp.module.favorite.service.FavoriteService;
import com.sdcp.module.product.dto.ProductListDTO;
import com.sdcp.security.RequireLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@Api(tags = "门户-收藏")
@RestController
@RequestMapping("/api/portal/favorite")
@RequiredArgsConstructor
public class PortalFavoriteController {

    private final FavoriteService favoriteService;

    @ApiOperation("收藏列表")
    @RequireLogin
    @GetMapping("/list")
    public R<PageResult<ProductListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "product") String type) {
        return R.ok(favoriteService.listFavorites(pageNum, pageSize, type));
    }

    @ApiOperation("添加收藏")
    @RequireLogin
    @PostMapping
    public R<Void> add(@Validated @RequestBody FavoriteRequest request) {
        favoriteService.addFavorite(request);
        return R.ok();
    }

    @ApiOperation("取消收藏")
    @RequireLogin
    @DeleteMapping
    public R<Void> remove(@Validated @RequestBody FavoriteRequest request) {
        favoriteService.removeFavorite(request);
        return R.ok();
    }

    @ApiOperation("检查是否收藏")
    @GetMapping("/check")
    public R<Map<String, Boolean>> check(
            @RequestParam Long targetId,
            @RequestParam(defaultValue = "product") String targetType) {
        boolean isFavorited = favoriteService.checkFavorite(targetId, targetType);
        return R.ok(Collections.singletonMap("isFavorited", isFavorited));
    }
}
