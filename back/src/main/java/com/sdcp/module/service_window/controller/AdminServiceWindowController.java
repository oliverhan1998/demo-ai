package com.sdcp.module.service_window.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.service_window.dto.ServiceItemDetailDTO;
import com.sdcp.module.service_window.dto.ServiceItemListDTO;
import com.sdcp.module.service_window.dto.ServiceItemSaveDTO;
import com.sdcp.module.service_window.service.ServiceWindowService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "管理端-办事窗口管理")
@RestController
@RequestMapping("/api/admin/service-window")
@RequireAdmin
@RequiredArgsConstructor
public class AdminServiceWindowController {

    private final ServiceWindowService serviceWindowService;

    @ApiOperation("服务列表")
    @GetMapping("/list")
    public R<PageResult<ServiceItemListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        return R.ok(serviceWindowService.listForAdmin(pageNum, pageSize, keyword, categoryId));
    }

    @ApiOperation("新增服务")
    @PostMapping
    public R<ServiceItemDetailDTO> create(@Validated @RequestBody ServiceItemSaveDTO dto) {
        return R.ok(serviceWindowService.save(dto));
    }

    @ApiOperation("编辑服务")
    @PutMapping("/{id}")
    public R<ServiceItemDetailDTO> update(@PathVariable Long id, @Validated @RequestBody ServiceItemSaveDTO dto) {
        return R.ok(serviceWindowService.update(id, dto));
    }

    @ApiOperation("删除服务")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        serviceWindowService.delete(id);
        return R.ok();
    }
}
