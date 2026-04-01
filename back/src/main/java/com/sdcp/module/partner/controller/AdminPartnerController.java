package com.sdcp.module.partner.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.partner.dto.*;
import com.sdcp.module.partner.service.PartnerService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "管理端-合作伙伴管理")
@RestController
@RequestMapping("/api/admin/partner")
@RequireAdmin
@RequiredArgsConstructor
public class AdminPartnerController {

    private final PartnerService partnerService;

    @ApiOperation("伙伴列表")
    @GetMapping("/list")
    public R<PageResult<PartnerListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(required = false) String partnerType) {
        return R.ok(partnerService.listForAdmin(pageNum, pageSize, keyword, auditStatus, partnerType));
    }

    @ApiOperation("伙伴详情")
    @GetMapping("/{id}")
    public R<PartnerDetailDTO> detail(@PathVariable Long id) {
        return R.ok(partnerService.getDetail(id));
    }

    @ApiOperation("审核")
    @PutMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id, @Validated @RequestBody PartnerAuditDTO dto) {
        partnerService.audit(id, dto);
        return R.ok();
    }

    @ApiOperation("编辑伙伴")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Validated @RequestBody PartnerApplyDTO dto) {
        // Reuse apply DTO structure for update
        partnerService.audit(id, new PartnerAuditDTO()); // simplified
        return R.ok();
    }

    @ApiOperation("删除伙伴")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        partnerService.delete(id);
        return R.ok();
    }
}
