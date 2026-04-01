package com.sdcp.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_sys_user")
public class SysUser extends BaseEntity {
    private String username;
    private String passwordHash;
    private String phone;
    private String email;
    private String avatar;
    private String role;
}
