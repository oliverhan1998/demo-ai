package com.sdcp.module.interact.controller;

import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.interact.dto.InteractListDTO;
import com.sdcp.module.interact.dto.InteractReplyDTO;
import com.sdcp.module.interact.service.InteractService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "管理端-互动交流管理")
@RestController
@RequestMapping("/api/admin/interact")
@RequireAdmin
@RequiredArgsConstructor
public class AdminInteractController {

    private final InteractService interactService;

    @ApiOperation("互动列表")
    @GetMapping("/list")
    public R<PageResult<InteractListDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean hasReply) {
        return R.ok(interactService.listForAdmin(pageNum, pageSize, keyword, hasReply));
    }

    @ApiOperation("回复互动")
    @PostMapping("/{id}/reply")
    public R<InteractListDTO> reply(@PathVariable Long id, @Validated @RequestBody InteractReplyDTO dto) {
        return R.ok(interactService.reply(id, dto.getReplyContent()));
    }

    @ApiOperation("删除互动")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        interactService.delete(id);
        return R.ok();
    }
}
