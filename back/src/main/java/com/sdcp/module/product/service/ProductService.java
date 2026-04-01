package com.sdcp.module.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.common.util.SecurityUtil;
import com.sdcp.module.category.service.CategoryService;
import com.sdcp.module.favorite.entity.UserFavorite;
import com.sdcp.module.favorite.repository.UserFavoriteMapper;
import com.sdcp.module.product.dto.*;
import com.sdcp.module.product.entity.Product;
import com.sdcp.module.product.entity.ProductSpec;
import com.sdcp.module.product.repository.ProductMapper;
import com.sdcp.module.product.repository.ProductSpecMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductSpecMapper productSpecMapper;
    private final CategoryService categoryService;
    private final UserFavoriteMapper userFavoriteMapper;

    public PageResult<ProductListDTO> listForAdmin(ProductQueryDTO query) {
        Page<Product> page = new Page<>(query.getPageNum(), query.getPageSize());
        String keyword = StringUtils.hasText(query.getKeyword()) ? query.getKeyword().trim() : null;
        // 使用原生SQL查询，绕过@TableLogic对SELECT的data_status=0自动过滤
        Page<Product> result = productMapper.selectAdminPage(page,
                query.getStatus(),
                keyword,
                query.getCategoryId(),
                query.getRegionId());
        List<ProductListDTO> records = result.getRecords().stream()
                .map(p -> toListDTO(p, Collections.emptySet()))
                .collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public PageResult<ProductListDTO> listForPortal(ProductQueryDTO query) {
        Page<Product> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getDataStatus, 0);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Product::getProductName, query.getKeyword())
                    .or().like(Product::getShopName, query.getKeyword()));
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, query.getCategoryId());
        }
        if (query.getRegionId() != null) {
            wrapper.eq(Product::getRegionId, query.getRegionId());
        }
        // Sorting
        String sortBy = query.getSortBy();
        boolean isAsc = "ASC".equalsIgnoreCase(query.getSortDir());
        if ("price".equals(sortBy)) {
            wrapper.orderBy(true, isAsc, Product::getPrice);
        } else if ("sales".equals(sortBy)) {
            wrapper.orderByDesc(Product::getSalesCount);
        } else if ("newest".equals(sortBy)) {
            wrapper.orderByDesc(Product::getCreateTime);
        } else {
            wrapper.orderByDesc(Product::getSalesCount);
        }

        Page<Product> result = productMapper.selectPage(page, wrapper);
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Set<Long> favoritedIds = getFavoritedProductIds(currentUserId);

        List<ProductListDTO> records = result.getRecords().stream()
                .map(p -> toListDTO(p, favoritedIds))
                .collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public ProductDetailDTO getDetail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getDataStatus() == 2) return null;

        ProductDetailDTO dto = new ProductDetailDTO();
        dto.setId(product.getId());
        dto.setProductName(product.getProductName());
        dto.setShopName(product.getShopName());
        dto.setCategoryId(product.getCategoryId());
        dto.setCategoryName(categoryService.getCategoryName(product.getCategoryId()));
        dto.setRegionId(product.getRegionId());
        dto.setRegionName(categoryService.getCategoryName(product.getRegionId()));
        dto.setPrice(product.getPrice());
        dto.setPriceUnit(product.getPriceUnit());
        dto.setBillingType(product.getBillingType());
        dto.setGpuModel(product.getGpuModel());
        dto.setGpuCount(product.getGpuCount());
        dto.setCpuSpec(product.getCpuSpec());
        dto.setMemorySize(product.getMemorySize());
        dto.setStorageSize(product.getStorageSize());
        dto.setBandwidth(product.getBandwidth());
        dto.setInventory(product.getInventory());
        dto.setSalesCount(product.getSalesCount());
        dto.setDescription(product.getDescription());

        Long currentUserId = SecurityUtil.getCurrentUserId();
        dto.setIsFavorited(isFavorited(currentUserId, id));

        List<ProductSpec> specs = productSpecMapper.selectList(
                new LambdaQueryWrapper<ProductSpec>()
                        .eq(ProductSpec::getProductId, id)
                        .orderByAsc(ProductSpec::getSortOrder));
        dto.setSpecList(specs.stream().map(s -> {
            ProductSpecDTO specDTO = new ProductSpecDTO();
            specDTO.setSpecName(s.getSpecName());
            specDTO.setSpecValue(s.getSpecValue());
            return specDTO;
        }).collect(Collectors.toList()));
        return dto;
    }

    @Transactional
    public ProductDetailDTO save(ProductSaveDTO saveDTO) {
        Product product = new Product();
        copyFromSaveDTO(product, saveDTO);
        productMapper.insert(product);
        saveSpecs(product.getId(), saveDTO.getSpecList());
        return getDetail(product.getId());
    }

    @Transactional
    public ProductDetailDTO update(Long id, ProductSaveDTO saveDTO) {
        Product product = productMapper.selectById(id);
        if (product == null) return null;
        copyFromSaveDTO(product, saveDTO);
        productMapper.updateById(product);
        saveSpecs(id, saveDTO.getSpecList());
        return getDetail(id);
    }

    private void copyFromSaveDTO(Product product, ProductSaveDTO dto) {
        product.setProductName(dto.getProductName());
        product.setShopName(dto.getShopName());
        product.setCategoryId(dto.getCategoryId());
        product.setRegionId(dto.getRegionId());
        product.setPrice(dto.getPrice());
        product.setPriceUnit(dto.getPriceUnit());
        product.setBillingType(dto.getBillingType());
        product.setGpuModel(dto.getGpuModel());
        product.setGpuCount(dto.getGpuCount());
        product.setCpuSpec(dto.getCpuSpec());
        product.setMemorySize(dto.getMemorySize());
        product.setStorageSize(dto.getStorageSize());
        product.setBandwidth(dto.getBandwidth());
        product.setInventory(dto.getInventory() != null ? dto.getInventory() : 0);
        product.setDescription(dto.getDescription());
    }

    private void saveSpecs(Long productId, List<ProductSpecDTO> specList) {
        productSpecMapper.delete(new LambdaQueryWrapper<ProductSpec>()
                .eq(ProductSpec::getProductId, productId));
        if (specList != null) {
            for (int i = 0; i < specList.size(); i++) {
                ProductSpec spec = new ProductSpec();
                spec.setProductId(productId);
                spec.setSpecName(specList.get(i).getSpecName());
                spec.setSpecValue(specList.get(i).getSpecValue());
                spec.setSortOrder(i);
                productSpecMapper.insert(spec);
            }
        }
    }

    private ProductListDTO toListDTO(Product p, Set<Long> favoritedIds) {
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
        dto.setIsFavorited(favoritedIds.contains(p.getId()));
        dto.setDataStatus(p.getDataStatus());
        return dto;
    }

    private Set<Long> getFavoritedProductIds(Long userId) {
        if (userId == null) return Collections.emptySet();
        List<UserFavorite> favorites = userFavoriteMapper.selectList(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getTargetType, "product"));
        return favorites.stream().map(UserFavorite::getTargetId).collect(Collectors.toSet());
    }

    private boolean isFavorited(Long userId, Long productId) {
        if (userId == null) return false;
        Long count = userFavoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getTargetId, productId)
                        .eq(UserFavorite::getTargetType, "product"));
        return count > 0;
    }
}
