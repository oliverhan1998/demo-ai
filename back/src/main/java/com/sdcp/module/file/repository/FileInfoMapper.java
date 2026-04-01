package com.sdcp.module.file.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdcp.module.file.entity.FileInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FileInfoMapper extends BaseMapper<FileInfo> {
}
