package com.sdcp.module.about.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.about.dto.AboutContentDTO;
import com.sdcp.module.about.service.AboutService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "门户-关于我们")
@RestController
@RequestMapping("/api/portal/about")
@RequiredArgsConstructor
public class PortalAboutController {

    private final AboutService aboutService;

    @ApiOperation("获取关于我们")
    @GetMapping
    public R<AboutContentDTO> get() {
        return R.ok(aboutService.getContent());
    }
}
