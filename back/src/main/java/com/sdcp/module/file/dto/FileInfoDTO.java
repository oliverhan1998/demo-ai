package com.sdcp.module.file.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FileInfoDTO {
    private Long id;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String fileExt;
    private String pathUrl;
    private LocalDateTime createTime;
}
