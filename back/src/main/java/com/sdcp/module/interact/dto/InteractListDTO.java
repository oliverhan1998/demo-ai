package com.sdcp.module.interact.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InteractListDTO {
    private Long id;
    private String title;
    private String content;
    private String authorName;
    private LocalDateTime createTime;
    private String replyContent;
    private String replyBy;
    private LocalDateTime replyTime;
}
