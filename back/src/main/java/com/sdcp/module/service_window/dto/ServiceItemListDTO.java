package com.sdcp.module.service_window.dto;

import lombok.Data;

@Data
public class ServiceItemListDTO {
    private Long id;
    private String title;
    private Long categoryId;
    private String categoryName;
}
