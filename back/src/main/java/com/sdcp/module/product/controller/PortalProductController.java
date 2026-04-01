package com.sdcp.module.product.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.category.dto.CategoryTreeDTO;
import com.sdcp.module.category.service.CategoryService;
import com.sdcp.module.product.dto.ProductDetailDTO;
import com.sdcp.module.product.dto.ProductListDTO;
import com.sdcp.module.product.dto.ProductQueryDTO;
import com.sdcp.module.product.service.ProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "门户-算力市场")
@RestController
@RequestMapping("/api/portal/product")
@RequiredArgsConstructor
public class PortalProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @ApiOperation("产品列表")
    @GetMapping("/list")
    public R<PageResult<ProductListDTO>> list(ProductQueryDTO query) {
        return R.ok(productService.listForPortal(query));
    }

    @ApiOperation("产品详情")
    @GetMapping("/{id}")
    public R<ProductDetailDTO> detail(@PathVariable Long id) {
        return R.ok(productService.getDetail(id));
    }

    @ApiOperation("产品分类树")
    @GetMapping("/categories")
    public R<List<CategoryTreeDTO>> categories() {
        return R.ok(categoryService.getTree("product"));
    }

    @ApiOperation("区域分类树")
    @GetMapping("/regions")
    public R<List<CategoryTreeDTO>> regions() {
        return R.ok(categoryService.getTree("region"));
    }
}
