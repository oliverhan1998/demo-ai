package com.sdcp.module.category.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.category.dto.CategorySaveDTO;
import com.sdcp.module.category.dto.CategoryTreeDTO;
import com.sdcp.module.category.service.CategoryService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "管理端-分类管理")
@RestController
@RequestMapping("/api/admin/category")
@RequireAdmin
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @ApiOperation("分类树")
    @GetMapping("/tree")
    public R<List<CategoryTreeDTO>> tree(@RequestParam String type) {
        return R.ok(categoryService.getTree(type));
    }

    @ApiOperation("新增分类")
    @PostMapping
    public R<CategoryTreeDTO> create(@Validated @RequestBody CategorySaveDTO dto) {
        return R.ok(categoryService.save(dto));
    }

    @ApiOperation("编辑分类")
    @PutMapping("/{id}")
    public R<CategoryTreeDTO> update(@PathVariable Long id, @RequestBody CategorySaveDTO dto) {
        return R.ok(categoryService.update(id, dto));
    }

    @ApiOperation("删除分类")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return R.ok();
    }
}
