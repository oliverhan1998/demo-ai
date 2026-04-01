package com.sdcp.module.policy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.module.category.service.CategoryService;
import com.sdcp.module.file.service.FileService;
import com.sdcp.module.policy.dto.*;
import com.sdcp.module.policy.entity.PolicyDocument;
import com.sdcp.module.policy.repository.PolicyDocumentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyDocumentMapper policyMapper;
    private final CategoryService categoryService;
    private final FileService fileService;

    public PageResult<PolicyListDTO> list(int pageNum, int pageSize, Long categoryId, String keyword) {
        Page<PolicyDocument> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PolicyDocument> wrapper = new LambdaQueryWrapper<PolicyDocument>()
                .eq(PolicyDocument::getDataStatus, 0);
        if (categoryId != null) wrapper.eq(PolicyDocument::getCategoryId, categoryId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(PolicyDocument::getTitle, keyword).or().like(PolicyDocument::getDocNo, keyword));
        }
        wrapper.orderByDesc(PolicyDocument::getPublishDate);
        Page<PolicyDocument> result = policyMapper.selectPage(page, wrapper);
        List<PolicyListDTO> records = result.getRecords().stream().map(this::toListDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public PolicyDetailDTO getDetail(Long id) {
        PolicyDocument doc = policyMapper.selectById(id);
        if (doc == null || doc.getDataStatus() == 2) return null;
        PolicyDetailDTO dto = new PolicyDetailDTO();
        dto.setId(doc.getId());
        dto.setTitle(doc.getTitle());
        dto.setDocNo(doc.getDocNo());
        dto.setIssuedBy(doc.getIssuedBy());
        dto.setCategoryId(doc.getCategoryId());
        dto.setCategoryName(categoryService.getCategoryName(doc.getCategoryId()));
        dto.setContent(doc.getContent());
        dto.setPublishDate(doc.getPublishDate());
        dto.setAttachments(fileService.getAttachments("policy", id));
        return dto;
    }

    @Transactional
    public PolicyDetailDTO save(PolicySaveDTO saveDTO) {
        PolicyDocument doc = new PolicyDocument();
        copyFromSaveDTO(doc, saveDTO);
        policyMapper.insert(doc);
        fileService.saveAttachments("policy", doc.getId(), saveDTO.getAttachmentFileIds());
        return getDetail(doc.getId());
    }

    @Transactional
    public PolicyDetailDTO update(Long id, PolicySaveDTO saveDTO) {
        PolicyDocument doc = policyMapper.selectById(id);
        if (doc == null) return null;
        copyFromSaveDTO(doc, saveDTO);
        policyMapper.updateById(doc);
        fileService.saveAttachments("policy", id, saveDTO.getAttachmentFileIds());
        return getDetail(id);
    }

    public void delete(Long id) {
        policyMapper.deleteById(id);
    }

    private void copyFromSaveDTO(PolicyDocument doc, PolicySaveDTO dto) {
        doc.setTitle(dto.getTitle());
        doc.setDocNo(dto.getDocNo());
        doc.setIssuedBy(dto.getIssuedBy());
        doc.setCategoryId(dto.getCategoryId());
        doc.setContent(dto.getContent());
        doc.setPublishDate(dto.getPublishDate());
    }

    private PolicyListDTO toListDTO(PolicyDocument d) {
        PolicyListDTO dto = new PolicyListDTO();
        dto.setId(d.getId());
        dto.setTitle(d.getTitle());
        dto.setDocNo(d.getDocNo());
        dto.setIssuedBy(d.getIssuedBy());
        dto.setCategoryId(d.getCategoryId());
        dto.setCategoryName(categoryService.getCategoryName(d.getCategoryId()));
        dto.setPublishDate(d.getPublishDate());
        return dto;
    }
}
