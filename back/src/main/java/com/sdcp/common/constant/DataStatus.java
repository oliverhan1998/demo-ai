package com.sdcp.common.constant;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public enum DataStatus {
    NORMAL(0, "正常"),
    DISABLED(1, "禁用"),
    DELETED(2, "删除");

    private final int value;
    private final String description;
}
