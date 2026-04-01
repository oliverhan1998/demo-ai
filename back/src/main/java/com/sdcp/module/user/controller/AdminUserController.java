package com.sdcp.module.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.common.result.R;
import com.sdcp.module.auth.dto.UserInfoDTO;
import com.sdcp.module.user.entity.SysUser;
import com.sdcp.module.user.repository.SysUserMapper;
import com.sdcp.security.RequireAdmin;
import cn.hutool.crypto.digest.BCrypt;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "管理端-用户管理")
@RestController
@RequestMapping("/api/admin/user")
@RequireAdmin
@RequiredArgsConstructor
public class AdminUserController {

    private final SysUserMapper userMapper;

    @ApiOperation("用户列表")
    @GetMapping("/list")
    public R<PageResult<UserInfoDTO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .ne(SysUser::getDataStatus, 2);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword).or().like(SysUser::getPhone, keyword));
        }
        if (status != null) wrapper.eq(SysUser::getDataStatus, status);
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = userMapper.selectPage(page, wrapper);
        List<UserInfoDTO> records = result.getRecords().stream().map(u -> {
            UserInfoDTO dto = new UserInfoDTO();
            dto.setUserId(u.getId());
            dto.setUsername(u.getUsername());
            dto.setPhone(u.getPhone());
            dto.setEmail(u.getEmail());
            dto.setAvatar(u.getAvatar());
            dto.setRole(u.getRole());
            return dto;
        }).collect(Collectors.toList());
        return R.ok(PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize()));
    }

    @ApiOperation("修改用户状态")
    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("dataStatus");
        if (status != null) {
            userMapper.updateStatusById(id, status);
        }
        return R.ok();
    }

    @ApiOperation("重置密码")
    @PutMapping("/{id}/reset-password")
    public R<Map<String, String>> resetPassword(@PathVariable Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null) {
            String tempPassword = "Sdcp@" + new Random().nextInt(9000 + 1000);
            user.setPasswordHash(BCrypt.hashpw(tempPassword, BCrypt.gensalt()));
            userMapper.updateById(user);
            return R.ok(Collections.singletonMap("tempPassword", tempPassword));
        }
        return R.fail("用户不存在");
    }
}
