package com.sdcp.module.service_window.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.module.category.service.CategoryService;
import com.sdcp.module.file.service.FileService;
import com.sdcp.module.service_window.dto.*;
import com.sdcp.module.service_window.entity.*;
import com.sdcp.module.service_window.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceWindowService {

    private final ServiceItemMapper serviceItemMapper;
    private final ServiceStepMapper serviceStepMapper;
    private final ServiceRequiredDocMapper requiredDocMapper;
    private final CategoryService categoryService;
    private final FileService fileService;

    public List<ServiceItemListDTO> listForPortal(Long categoryId) {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<ServiceItem>()
                .eq(ServiceItem::getDataStatus, 0);
        if (categoryId != null) wrapper.eq(ServiceItem::getCategoryId, categoryId);
        wrapper.orderByAsc(ServiceItem::getId);
        List<ServiceItem> items = serviceItemMapper.selectList(wrapper);
        return items.stream().map(i -> {
            ServiceItemListDTO dto = new ServiceItemListDTO();
            dto.setId(i.getId());
            dto.setTitle(i.getTitle());
            dto.setCategoryId(i.getCategoryId());
            dto.setCategoryName(categoryService.getCategoryName(i.getCategoryId()));
            return dto;
        }).collect(Collectors.toList());
    }

    public PageResult<ServiceItemListDTO> listForAdmin(int pageNum, int pageSize, String keyword, Long categoryId) {
        Page<ServiceItem> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<ServiceItem>()
                .eq(ServiceItem::getDataStatus, 0);
        if (StringUtils.hasText(keyword)) wrapper.like(ServiceItem::getTitle, keyword);
        if (categoryId != null) wrapper.eq(ServiceItem::getCategoryId, categoryId);
        wrapper.orderByAsc(ServiceItem::getId);
        Page<ServiceItem> result = serviceItemMapper.selectPage(page, wrapper);
        List<ServiceItemListDTO> records = result.getRecords().stream().map(i -> {
            ServiceItemListDTO dto = new ServiceItemListDTO();
            dto.setId(i.getId());
            dto.setTitle(i.getTitle());
            dto.setCategoryId(i.getCategoryId());
            dto.setCategoryName(categoryService.getCategoryName(i.getCategoryId()));
            return dto;
        }).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public ServiceItemDetailDTO getDetail(Long id) {
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null || item.getDataStatus() == 2) return null;
        ServiceItemDetailDTO dto = new ServiceItemDetailDTO();
        dto.setId(item.getId());
        dto.setTitle(item.getTitle());
        dto.setCategoryId(item.getCategoryId());
        dto.setCategoryName(categoryService.getCategoryName(item.getCategoryId()));

        List<ServiceStep> steps = serviceStepMapper.selectList(
                new LambdaQueryWrapper<ServiceStep>()
                        .eq(ServiceStep::getServiceItemId, id)
                        .orderByAsc(ServiceStep::getSortOrder));
        dto.setProcessSteps(steps.stream().map(s -> {
            ServiceStepDTO stepDTO = new ServiceStepDTO();
            stepDTO.setStepNo(s.getStepNo());
            stepDTO.setTitle(s.getTitle());
            stepDTO.setDescription(s.getDescription());
            return stepDTO;
        }).collect(Collectors.toList()));

        List<ServiceRequiredDoc> docs = requiredDocMapper.selectList(
                new LambdaQueryWrapper<ServiceRequiredDoc>()
                        .eq(ServiceRequiredDoc::getServiceItemId, id)
                        .orderByAsc(ServiceRequiredDoc::getSortOrder));
        dto.setRequiredDocuments(docs.stream().map(ServiceRequiredDoc::getDocName).collect(Collectors.toList()));

        dto.setDownloadableForms(fileService.getAttachments("service_window", id));
        return dto;
    }

    @Transactional
    public ServiceItemDetailDTO save(ServiceItemSaveDTO saveDTO) {
        ServiceItem item = new ServiceItem();
        item.setTitle(saveDTO.getTitle());
        item.setCategoryId(saveDTO.getCategoryId());
        serviceItemMapper.insert(item);
        saveStepsAndDocs(item.getId(), saveDTO);
        fileService.saveAttachments("service_window", item.getId(), saveDTO.getFormFileIds());
        return getDetail(item.getId());
    }

    @Transactional
    public ServiceItemDetailDTO update(Long id, ServiceItemSaveDTO saveDTO) {
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null) return null;
        item.setTitle(saveDTO.getTitle());
        item.setCategoryId(saveDTO.getCategoryId());
        serviceItemMapper.updateById(item);
        saveStepsAndDocs(id, saveDTO);
        fileService.saveAttachments("service_window", id, saveDTO.getFormFileIds());
        return getDetail(id);
    }

    @Transactional
    public void delete(Long id) {
        serviceItemMapper.deleteById(id);
        serviceStepMapper.delete(new LambdaQueryWrapper<ServiceStep>().eq(ServiceStep::getServiceItemId, id));
        requiredDocMapper.delete(new LambdaQueryWrapper<ServiceRequiredDoc>().eq(ServiceRequiredDoc::getServiceItemId, id));
    }

    private void saveStepsAndDocs(Long itemId, ServiceItemSaveDTO dto) {
        serviceStepMapper.delete(new LambdaQueryWrapper<ServiceStep>().eq(ServiceStep::getServiceItemId, itemId));
        if (dto.getProcessSteps() != null) {
            for (int i = 0; i < dto.getProcessSteps().size(); i++) {
                ServiceStepDTO stepDTO = dto.getProcessSteps().get(i);
                ServiceStep step = new ServiceStep();
                step.setServiceItemId(itemId);
                step.setStepNo(stepDTO.getStepNo() != null ? stepDTO.getStepNo() : i + 1);
                step.setTitle(stepDTO.getTitle());
                step.setDescription(stepDTO.getDescription());
                step.setSortOrder(i);
                serviceStepMapper.insert(step);
            }
        }
        requiredDocMapper.delete(new LambdaQueryWrapper<ServiceRequiredDoc>().eq(ServiceRequiredDoc::getServiceItemId, itemId));
        if (dto.getRequiredDocuments() != null) {
            for (int i = 0; i < dto.getRequiredDocuments().size(); i++) {
                ServiceRequiredDoc doc = new ServiceRequiredDoc();
                doc.setServiceItemId(itemId);
                doc.setDocName(dto.getRequiredDocuments().get(i));
                doc.setSortOrder(i);
                requiredDocMapper.insert(doc);
            }
        }
    }
}
