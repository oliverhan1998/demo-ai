package com.sdcp.module.file.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_file_info")
public class FileInfo extends BaseEntity {
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String fileExt;
    private String bucketName;
    private String objectName;
    private String pathUrl;
    private Long uploaderId;
}
