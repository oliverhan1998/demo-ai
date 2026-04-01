package com.sdcp.module.instruction.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdcp.module.instruction.entity.Instruction;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InstructionMapper extends BaseMapper<Instruction> {
}
