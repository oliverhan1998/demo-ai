package com.sdcp.module.partner.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.partner.dto.PartnerApplyDTO;
import com.sdcp.module.partner.dto.PartnerDetailDTO;
import com.sdcp.module.partner.dto.PartnerListDTO;
import com.sdcp.module.partner.service.PartnerService;
import com.sdcp.security.RequireLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "门户-入驻企业")
@RestController
@RequestMapping("/api/portal/partner")
@RequiredArgsConstructor
public class PortalPartnerController {

    private final PartnerService partnerService;

    @ApiOperation("企业列表")
    @GetMapping("/list")
    public R<PageResult<PartnerListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String partnerType,
            @RequestParam(required = false) String keyword) {
        return R.ok(partnerService.listForPortal(pageNum, pageSize, partnerType, keyword));
    }

    @ApiOperation("企业详情")
    @GetMapping("/{id}")
    public R<PartnerDetailDTO> detail(@PathVariable Long id) {
        return R.ok(partnerService.getDetail(id));
    }

    @ApiOperation("申请入驻")
    @RequireLogin
    @PostMapping("/apply")
    public R<Void> apply(@Validated @RequestBody PartnerApplyDTO applyDTO) {
        partnerService.apply(applyDTO);
        return R.ok();
    }
}
