package com.sdcp.module.instruction.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.category.dto.CategoryTreeDTO;
import com.sdcp.module.category.service.CategoryService;
import com.sdcp.module.instruction.dto.InstructionDetailDTO;
import com.sdcp.module.instruction.dto.InstructionListDTO;
import com.sdcp.module.instruction.service.InstructionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "门户-操作指南")
@RestController
@RequestMapping("/api/portal/instruction")
@RequiredArgsConstructor
public class PortalInstructionController {

    private final InstructionService instructionService;
    private final CategoryService categoryService;

    @ApiOperation("指南列表")
    @GetMapping("/list")
    public R<PageResult<InstructionListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return R.ok(instructionService.list(pageNum, pageSize, categoryId, keyword));
    }

    @ApiOperation("指南详情")
    @GetMapping("/{id}")
    public R<InstructionDetailDTO> detail(@PathVariable Long id) {
        return R.ok(instructionService.getDetail(id));
    }

    @ApiOperation("指南分类")
    @GetMapping("/categories")
    public R<List<CategoryTreeDTO>> categories() {
        return R.ok(categoryService.getTree("instruction"));
    }
}
