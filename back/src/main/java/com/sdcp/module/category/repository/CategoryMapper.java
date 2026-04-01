package com.sdcp.module.category.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdcp.module.category.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
