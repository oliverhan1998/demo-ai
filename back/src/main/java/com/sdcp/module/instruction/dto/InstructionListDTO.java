package com.sdcp.module.instruction.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class InstructionListDTO {
    private Long id;
    private String title;
    private Long categoryId;
    private String categoryName;
    private LocalDate publishDate;
}
