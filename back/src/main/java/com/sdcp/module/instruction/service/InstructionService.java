package com.sdcp.module.instruction.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.module.category.service.CategoryService;
import com.sdcp.module.file.service.FileService;
import com.sdcp.module.instruction.dto.*;
import com.sdcp.module.instruction.entity.Instruction;
import com.sdcp.module.instruction.repository.InstructionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InstructionService {

    private final InstructionMapper instructionMapper;
    private final CategoryService categoryService;
    private final FileService fileService;

    public PageResult<InstructionListDTO> list(int pageNum, int pageSize, Long categoryId, String keyword) {
        Page<Instruction> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Instruction> wrapper = new LambdaQueryWrapper<Instruction>()
                .eq(Instruction::getDataStatus, 0);
        if (categoryId != null) wrapper.eq(Instruction::getCategoryId, categoryId);
        if (StringUtils.hasText(keyword)) wrapper.like(Instruction::getTitle, keyword);
        wrapper.orderByDesc(Instruction::getPublishDate);
        Page<Instruction> result = instructionMapper.selectPage(page, wrapper);
        List<InstructionListDTO> records = result.getRecords().stream().map(this::toListDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public InstructionDetailDTO getDetail(Long id) {
        Instruction inst = instructionMapper.selectById(id);
        if (inst == null || inst.getDataStatus() == 2) return null;
        InstructionDetailDTO dto = new InstructionDetailDTO();
        dto.setId(inst.getId());
        dto.setTitle(inst.getTitle());
        dto.setCategoryId(inst.getCategoryId());
        dto.setCategoryName(categoryService.getCategoryName(inst.getCategoryId()));
        dto.setContent(inst.getContent());
        dto.setPublishDate(inst.getPublishDate());
        dto.setAttachments(fileService.getAttachments("instruction", id));
        return dto;
    }

    @Transactional
    public InstructionDetailDTO save(InstructionSaveDTO saveDTO) {
        Instruction inst = new Instruction();
        inst.setTitle(saveDTO.getTitle());
        inst.setCategoryId(saveDTO.getCategoryId());
        inst.setContent(saveDTO.getContent());
        inst.setPublishDate(saveDTO.getPublishDate());
        instructionMapper.insert(inst);
        fileService.saveAttachments("instruction", inst.getId(), saveDTO.getAttachmentFileIds());
        return getDetail(inst.getId());
    }

    @Transactional
    public InstructionDetailDTO update(Long id, InstructionSaveDTO saveDTO) {
        Instruction inst = instructionMapper.selectById(id);
        if (inst == null) return null;
        inst.setTitle(saveDTO.getTitle());
        inst.setCategoryId(saveDTO.getCategoryId());
        inst.setContent(saveDTO.getContent());
        inst.setPublishDate(saveDTO.getPublishDate());
        instructionMapper.updateById(inst);
        fileService.saveAttachments("instruction", id, saveDTO.getAttachmentFileIds());
        return getDetail(id);
    }

    public void delete(Long id) {
        instructionMapper.deleteById(id);
    }

    private InstructionListDTO toListDTO(Instruction i) {
        InstructionListDTO dto = new InstructionListDTO();
        dto.setId(i.getId());
        dto.setTitle(i.getTitle());
        dto.setCategoryId(i.getCategoryId());
        dto.setCategoryName(categoryService.getCategoryName(i.getCategoryId()));
        dto.setPublishDate(i.getPublishDate());
        return dto;
    }
}
