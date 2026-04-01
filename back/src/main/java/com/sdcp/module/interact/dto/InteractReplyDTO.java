package com.sdcp.module.interact.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class InteractReplyDTO {
    @NotBlank(message = "回复内容不能为空")
    private String replyContent;
}
