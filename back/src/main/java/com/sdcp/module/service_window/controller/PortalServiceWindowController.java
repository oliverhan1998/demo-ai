package com.sdcp.module.service_window.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.service_window.dto.ServiceItemDetailDTO;
import com.sdcp.module.service_window.dto.ServiceItemListDTO;
import com.sdcp.module.service_window.service.ServiceWindowService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "门户-办事窗口")
@RestController
@RequestMapping("/api/portal/service-window")
@RequiredArgsConstructor
public class PortalServiceWindowController {

    private final ServiceWindowService serviceWindowService;

    @ApiOperation("服务列表")
    @GetMapping("/list")
    public R<List<ServiceItemListDTO>> list(@RequestParam(required = false) Long categoryId) {
        return R.ok(serviceWindowService.listForPortal(categoryId));
    }

    @ApiOperation("服务详情")
    @GetMapping("/{id}")
    public R<ServiceItemDetailDTO> detail(@PathVariable Long id) {
        return R.ok(serviceWindowService.getDetail(id));
    }
}
