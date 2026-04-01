package com.sdcp.module.instruction.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_instruction")
public class Instruction extends BaseEntity {
    private String title;
    private Long categoryId;
    private String content;
    private LocalDate publishDate;
}
