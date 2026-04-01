package com.sdcp.module.favorite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.common.util.SecurityUtil;
import com.sdcp.module.favorite.dto.FavoriteRequest;
import com.sdcp.module.favorite.entity.UserFavorite;
import com.sdcp.module.favorite.repository.UserFavoriteMapper;
import com.sdcp.module.product.dto.ProductListDTO;
import com.sdcp.module.product.entity.Product;
import com.sdcp.module.product.repository.ProductMapper;
import com.sdcp.module.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final UserFavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;
    private final CategoryService categoryService;

    public PageResult<ProductListDTO> listFavorites(int pageNum, int pageSize, String type) {
        Long userId = SecurityUtil.getCurrentUserId();
        Page<UserFavorite> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserFavorite> wrapper = new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getTargetType, type != null ? type : "product")
                .orderByDesc(UserFavorite::getCreateTime);
        Page<UserFavorite> result = favoriteMapper.selectPage(page, wrapper);

        List<Long> productIds = result.getRecords().stream()
                .map(UserFavorite::getTargetId).collect(Collectors.toList());
        if (productIds.isEmpty()) {
            return PageResult.empty(pageNum, pageSize);
        }
        List<Product> products = productMapper.selectBatchIds(productIds);
        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<ProductListDTO> records = productIds.stream()
                .map(productMap::get)
                .filter(Objects::nonNull)
                .map(p -> {
                    ProductListDTO dto = new ProductListDTO();
                    dto.setId(p.getId());
                    dto.setProductName(p.getProductName());
                    dto.setShopName(p.getShopName());
                    dto.setCategoryId(p.getCategoryId());
                    dto.setCategoryName(categoryService.getCategoryName(p.getCategoryId()));
                    dto.setRegionId(p.getRegionId());
                    dto.setRegionName(categoryService.getCategoryName(p.getRegionId()));
                    dto.setPrice(p.getPrice());
                    dto.setPriceUnit(p.getPriceUnit());
                    dto.setBillingType(p.getBillingType());
                    dto.setGpuModel(p.getGpuModel());
                    dto.setGpuCount(p.getGpuCount());
                    dto.setCpuSpec(p.getCpuSpec());
                    dto.setMemorySize(p.getMemorySize());
                    dto.setStorageSize(p.getStorageSize());
                    dto.setBandwidth(p.getBandwidth());
                    dto.setInventory(p.getInventory());
                    dto.setSalesCount(p.getSalesCount());
                    dto.setIsFavorited(true);
                    return dto;
                })
                .collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public void addFavorite(FavoriteRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getTargetId, request.getTargetId())
                        .eq(UserFavorite::getTargetType, request.getTargetType()));
        if (count > 0) return;
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setTargetId(request.getTargetId());
        favorite.setTargetType(request.getTargetType());
        favoriteMapper.insert(favorite);
    }

    public void removeFavorite(FavoriteRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        favoriteMapper.delete(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getTargetId, request.getTargetId())
                        .eq(UserFavorite::getTargetType, request.getTargetType()));
    }

    public boolean checkFavorite(Long targetId, String targetType) {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) return false;
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getTargetId, targetId)
                        .eq(UserFavorite::getTargetType, targetType));
        return count > 0;
    }
}
