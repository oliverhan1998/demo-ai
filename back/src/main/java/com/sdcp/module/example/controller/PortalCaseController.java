package com.sdcp.module.example.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.example.dto.ExampleCaseDetailDTO;
import com.sdcp.module.example.dto.ExampleCaseListDTO;
import com.sdcp.module.example.service.ExampleCaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "门户-优秀案例")
@RestController
@RequestMapping("/api/portal/case")
@RequiredArgsConstructor
public class PortalCaseController {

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
    public R<ExampleCaseDetailDTO> detail(@PathVariable Long id) {
        return R.ok(exampleCaseService.getDetail(id));
    }
}
