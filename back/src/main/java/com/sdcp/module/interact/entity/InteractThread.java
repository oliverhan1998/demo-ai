package com.sdcp.module.interact.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_interact_thread")
public class InteractThread extends BaseEntity {
    private String title;
    private String content;
    private Long authorId;
    private String authorName;
    private String replyContent;
    private String replyBy;
    private LocalDateTime replyTime;
}
