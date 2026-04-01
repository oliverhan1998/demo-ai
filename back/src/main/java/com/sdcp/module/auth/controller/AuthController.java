package com.sdcp.module.auth.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.auth.dto.*;
import com.sdcp.module.auth.service.AuthService;
import com.sdcp.security.RequireLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "认证管理")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public R<LoginResponse> login(@Validated @RequestBody LoginRequest request) {
        return R.ok(authService.login(request));
    }

    @ApiOperation("注册")
    @PostMapping("/register")
    public R<UserInfoDTO> register(@Validated @RequestBody RegisterRequest request) {
        return R.ok(authService.register(request));
    }

    @ApiOperation("刷新Token")
    @PostMapping("/refresh")
    public R<TokenResponse> refresh(@Validated @RequestBody RefreshTokenRequest request) {
        return R.ok(authService.refreshToken(request));
    }

    @ApiOperation("退出登录")
    @RequireLogin
    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok();
    }

    @ApiOperation("修改密码")
    @RequireLogin
    @PutMapping("/password")
    public R<Void> changePassword(@Validated @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return R.ok();
    }

    @ApiOperation("获取当前用户信息")
    @RequireLogin
    @GetMapping("/current-user")
    public R<UserInfoDTO> currentUser() {
        return R.ok(authService.getCurrentUser());
    }
}
