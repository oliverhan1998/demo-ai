package com.sdcp.module.favorite.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdcp.module.favorite.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {
}
