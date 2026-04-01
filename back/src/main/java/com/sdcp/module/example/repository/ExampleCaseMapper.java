package com.sdcp.module.example.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdcp.module.example.entity.ExampleCase;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExampleCaseMapper extends BaseMapper<ExampleCase> {
}
