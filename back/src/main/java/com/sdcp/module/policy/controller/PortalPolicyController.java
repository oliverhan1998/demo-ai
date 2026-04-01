package com.sdcp.module.policy.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.category.dto.CategoryTreeDTO;
import com.sdcp.module.category.service.CategoryService;
import com.sdcp.module.policy.dto.PolicyDetailDTO;
import com.sdcp.module.policy.dto.PolicyListDTO;
import com.sdcp.module.policy.service.PolicyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "门户-政策服务")
@RestController
@RequestMapping("/api/portal/policy")
@RequiredArgsConstructor
public class PortalPolicyController {

    private final PolicyService policyService;
    private final CategoryService categoryService;

    @ApiOperation("政策列表")
    @GetMapping("/list")
    public R<PageResult<PolicyListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return R.ok(policyService.list(pageNum, pageSize, categoryId, keyword));
    }

    @ApiOperation("政策详情")
    @GetMapping("/{id}")
    public R<PolicyDetailDTO> detail(@PathVariable Long id) {
        return R.ok(policyService.getDetail(id));
    }

    @ApiOperation("政策分类")
    @GetMapping("/categories")
    public R<List<CategoryTreeDTO>> categories() {
        return R.ok(categoryService.getTree("policy"));
    }
}
