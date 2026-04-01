package com.sdcp.module.about.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.about.dto.AboutContentDTO;
import com.sdcp.module.about.service.AboutService;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "管理端-关于我们管理")
@RestController
@RequestMapping("/api/admin/about")
@RequireAdmin
@RequiredArgsConstructor
public class AdminAboutController {

    private final AboutService aboutService;

    @ApiOperation("获取关于我们")
    @GetMapping
    public R<AboutContentDTO> get() {
        return R.ok(aboutService.getContent());
    }

    @ApiOperation("更新关于我们")
    @PutMapping
    public R<Void> update(@RequestBody Map<String, String> body) {
        aboutService.updateContent(body.get("content"));
        return R.ok();
    }
}
