package com.sdcp.module.policy.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.policy.dto.PolicyDetailDTO;
import com.sdcp.module.policy.dto.PolicyListDTO;
import com.sdcp.module.policy.dto.PolicySaveDTO;
import com.sdcp.module.policy.service.PolicyService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "管理端-政策管理")
@RestController
@RequestMapping("/api/admin/policy")
@RequireAdmin
@RequiredArgsConstructor
public class AdminPolicyController {

    private final PolicyService policyService;

    @ApiOperation("政策列表")
    @GetMapping("/list")
    public R<PageResult<PolicyListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return R.ok(policyService.list(pageNum, pageSize, categoryId, keyword));
    }

    @ApiOperation("新增政策")
    @PostMapping
    public R<PolicyDetailDTO> create(@Validated @RequestBody PolicySaveDTO dto) {
        return R.ok(policyService.save(dto));
    }

    @ApiOperation("编辑政策")
    @PutMapping("/{id}")
    public R<PolicyDetailDTO> update(@PathVariable Long id, @Validated @RequestBody PolicySaveDTO dto) {
        return R.ok(policyService.update(id, dto));
    }

    @ApiOperation("删除政策")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        policyService.delete(id);
        return R.ok();
    }
}
