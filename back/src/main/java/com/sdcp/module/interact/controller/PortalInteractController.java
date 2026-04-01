package com.sdcp.module.interact.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.interact.dto.InteractListDTO;
import com.sdcp.module.interact.dto.InteractSubmitDTO;
import com.sdcp.module.interact.service.InteractService;
import com.sdcp.security.RequireLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "门户-互动交流")
@RestController
@RequestMapping("/api/portal/interact")
@RequiredArgsConstructor
public class PortalInteractController {

    private final InteractService interactService;

    @ApiOperation("互动列表")
    @GetMapping("/list")
    public R<PageResult<InteractListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return R.ok(interactService.list(pageNum, pageSize, keyword));
    }

    @ApiOperation("提交留言")
    @RequireLogin
    @PostMapping
    public R<InteractListDTO> submit(@Validated @RequestBody InteractSubmitDTO request) {
        return R.ok(interactService.submit(request));
    }

    @ApiOperation("互动详情")
    @GetMapping("/{id}")
    public R<InteractListDTO> detail(@PathVariable Long id) {
        return R.ok(interactService.getDetail(id));
    }
}
