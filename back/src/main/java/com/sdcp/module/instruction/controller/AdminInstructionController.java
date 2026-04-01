package com.sdcp.module.instruction.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.instruction.dto.InstructionDetailDTO;
import com.sdcp.module.instruction.dto.InstructionListDTO;
import com.sdcp.module.instruction.dto.InstructionSaveDTO;
import com.sdcp.module.instruction.service.InstructionService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "管理端-操作指南管理")
@RestController
@RequestMapping("/api/admin/instruction")
@RequireAdmin
@RequiredArgsConstructor
public class AdminInstructionController {

    private final InstructionService instructionService;

    @ApiOperation("指南列表")
    @GetMapping("/list")
    public R<PageResult<InstructionListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return R.ok(instructionService.list(pageNum, pageSize, categoryId, keyword));
    }

    @ApiOperation("新增指南")
    @PostMapping
    public R<InstructionDetailDTO> create(@Validated @RequestBody InstructionSaveDTO dto) {
        return R.ok(instructionService.save(dto));
    }

    @ApiOperation("编辑指南")
    @PutMapping("/{id}")
    public R<InstructionDetailDTO> update(@PathVariable Long id, @Validated @RequestBody InstructionSaveDTO dto) {
        return R.ok(instructionService.update(id, dto));
    }

    @ApiOperation("删除指南")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        instructionService.delete(id);
        return R.ok();
    }
}
