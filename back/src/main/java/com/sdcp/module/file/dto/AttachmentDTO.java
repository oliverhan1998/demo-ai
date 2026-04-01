package com.sdcp.module.file.dto;

import lombok.Data;

@Data
public class AttachmentDTO {
    private Long fileId;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String pathUrl;
}
