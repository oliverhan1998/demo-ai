package com.sdcp.module.example.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_example_case")
public class ExampleCase extends BaseEntity {
    private String title;
    private String industryTag;
    private String enterpriseName;
    private Long coverImage;
    private String content;
    private String outcomes;
    private LocalDate publishDate;
}
