package com.sdcp.module.product.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.product.dto.ProductDetailDTO;
import com.sdcp.module.product.dto.ProductListDTO;
import com.sdcp.module.product.dto.ProductQueryDTO;
import com.sdcp.module.product.dto.ProductSaveDTO;
import com.sdcp.module.product.repository.ProductMapper;
import com.sdcp.module.product.service.ProductService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "管理端-产品管理")
@RestController
@RequestMapping("/api/admin/product")
@RequireAdmin
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    @ApiOperation("产品列表")
    @GetMapping("/list")
    public R<PageResult<ProductListDTO>> list(ProductQueryDTO query) {
        return R.ok(productService.listForAdmin(query));
    }

    @ApiOperation("产品详情")
    @GetMapping("/{id}")
    public R<ProductDetailDTO> detail(@PathVariable Long id) {
        return R.ok(productService.getDetail(id));
    }

    @ApiOperation("新增产品")
    @PostMapping
    public R<ProductDetailDTO> create(@Validated @RequestBody ProductSaveDTO saveDTO) {
        return R.ok(productService.save(saveDTO));
    }

    @ApiOperation("编辑产品")
    @PutMapping("/{id}")
    public R<ProductDetailDTO> update(@PathVariable Long id, @Validated @RequestBody ProductSaveDTO saveDTO) {
        return R.ok(productService.update(id, saveDTO));
    }

    @ApiOperation("删除产品")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        productMapper.deleteById(id);
        return R.ok();
    }

    @ApiOperation("修改产品状态")
    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("dataStatus");
        if (status != null) {
            productMapper.updateStatusById(id, status);
        }
        return R.ok();
    }
}
