package com.sdcp.module.user.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdcp.module.user.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 直接更新 data_status，绕过 @TableLogic 的自动 WHERE 条件
     */
    @Update("UPDATE t_sys_user SET data_status = #{status} WHERE id = #{id}")
    int updateStatusById(@Param("id") Long id, @Param("status") Integer status);
}
