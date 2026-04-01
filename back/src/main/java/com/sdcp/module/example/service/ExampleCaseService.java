package com.sdcp.module.example.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.module.example.dto.*;
import com.sdcp.module.example.entity.ExampleCase;
import com.sdcp.module.example.repository.ExampleCaseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExampleCaseService {

    private final ExampleCaseMapper caseMapper;

    public List<ExampleCaseListDTO> getLatestCases(int limit) {
        List<ExampleCase> cases = caseMapper.selectList(
                new LambdaQueryWrapper<ExampleCase>()
                        .eq(ExampleCase::getDataStatus, 0)
                        .orderByDesc(ExampleCase::getPublishDate)
                        .last("LIMIT " + limit));
        return cases.stream().map(this::toListDTO).collect(Collectors.toList());
    }

    public PageResult<ExampleCaseListDTO> list(int pageNum, int pageSize, String industryTag, String keyword) {
        Page<ExampleCase> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExampleCase> wrapper = new LambdaQueryWrapper<ExampleCase>()
                .eq(ExampleCase::getDataStatus, 0);
        if (StringUtils.hasText(industryTag)) wrapper.eq(ExampleCase::getIndustryTag, industryTag);
        if (StringUtils.hasText(keyword)) wrapper.like(ExampleCase::getTitle, keyword);
        wrapper.orderByDesc(ExampleCase::getPublishDate);
        Page<ExampleCase> result = caseMapper.selectPage(page, wrapper);
        List<ExampleCaseListDTO> records = result.getRecords().stream().map(this::toListDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public ExampleCaseDetailDTO getDetail(Long id) {
        ExampleCase c = caseMapper.selectById(id);
        if (c == null || c.getDataStatus() == 2) return null;
        ExampleCaseDetailDTO dto = new ExampleCaseDetailDTO();
        dto.setId(c.getId());
        dto.setTitle(c.getTitle());
        dto.setIndustryTag(c.getIndustryTag());
        dto.setEnterpriseName(c.getEnterpriseName());
        dto.setCoverImage(c.getCoverImage() != null ? String.valueOf(c.getCoverImage()) : null);
        dto.setCoverImageUrl(c.getCoverImage() != null ? "/api/file/download/" + c.getCoverImage() : null);
        dto.setContent(c.getContent());
        dto.setOutcomes(c.getOutcomes());
        dto.setPublishDate(c.getPublishDate());
        return dto;
    }

    public ExampleCaseDetailDTO save(ExampleCaseSaveDTO saveDTO) {
        ExampleCase c = new ExampleCase();
        copyFromSaveDTO(c, saveDTO);
        caseMapper.insert(c);
        return getDetail(c.getId());
    }

    public ExampleCaseDetailDTO update(Long id, ExampleCaseSaveDTO saveDTO) {
        ExampleCase c = caseMapper.selectById(id);
        if (c == null) return null;
        copyFromSaveDTO(c, saveDTO);
        caseMapper.updateById(c);
        return getDetail(id);
    }

    public void delete(Long id) {
        caseMapper.deleteById(id);
    }

    private void copyFromSaveDTO(ExampleCase c, ExampleCaseSaveDTO dto) {
        c.setTitle(dto.getTitle());
        c.setIndustryTag(dto.getIndustryTag());
        c.setEnterpriseName(dto.getEnterpriseName());
        c.setCoverImage(dto.getCoverImage());
        c.setContent(dto.getContent());
        c.setOutcomes(dto.getOutcomes());
        c.setPublishDate(dto.getPublishDate());
    }

    private ExampleCaseListDTO toListDTO(ExampleCase c) {
        ExampleCaseListDTO dto = new ExampleCaseListDTO();
        dto.setId(c.getId());
        dto.setTitle(c.getTitle());
        dto.setIndustryTag(c.getIndustryTag());
        dto.setEnterpriseName(c.getEnterpriseName());
        dto.setCoverImageUrl(c.getCoverImage() != null ? "/api/file/download/" + c.getCoverImage() : null);
        dto.setPublishDate(c.getPublishDate());
        return dto;
    }
}
