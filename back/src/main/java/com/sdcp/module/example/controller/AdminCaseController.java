package com.sdcp.module.example.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.example.dto.ExampleCaseDetailDTO;
import com.sdcp.module.example.dto.ExampleCaseListDTO;
import com.sdcp.module.example.dto.ExampleCaseSaveDTO;
import com.sdcp.module.example.service.ExampleCaseService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "管理端-优秀案例管理")
@RestController
@RequestMapping("/api/admin/case")
@RequireAdmin
@RequiredArgsConstructor
public class AdminCaseController {

    private final ExampleCaseService exampleCaseService;

    @ApiOperation("案例列表")
    @GetMapping("/list")
    public R<PageResult<ExampleCaseListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String industryTag,
            @RequestParam(required = false) String keyword) {
        return R.ok(exampleCaseService.list(pageNum, pageSize, industryTag, keyword));
    }

    @ApiOperation("案例详情")
    @GetMapping("/{id}")
    public R<ExampleCaseDetailDTO> getById(@PathVariable Long id) {
        ExampleCaseDetailDTO detail = exampleCaseService.getDetail(id);
        if (detail == null) {
            return R.fail("案例不存在");
        }
        return R.ok(detail);
    }

    @ApiOperation("新增案例")
    @PostMapping
    public R<ExampleCaseDetailDTO> create(@Validated @RequestBody ExampleCaseSaveDTO dto) {
        return R.ok(exampleCaseService.save(dto));
    }

    @ApiOperation("编辑案例")
    @PutMapping("/{id}")
    public R<ExampleCaseDetailDTO> update(@PathVariable Long id, @Validated @RequestBody ExampleCaseSaveDTO dto) {
        return R.ok(exampleCaseService.update(id, dto));
    }

    @ApiOperation("删除案例")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        exampleCaseService.delete(id);
        return R.ok();
    }
}
