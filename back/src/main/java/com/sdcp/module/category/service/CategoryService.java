package com.sdcp.module.category.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sdcp.module.category.dto.CategoryTreeDTO;
import com.sdcp.module.category.dto.CategorySaveDTO;
import com.sdcp.module.category.entity.Category;
import com.sdcp.module.category.repository.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public List<CategoryTreeDTO> getTree(String categoryType) {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getCategoryType, categoryType)
                        .eq(Category::getDataStatus, 0)
                        .orderByAsc(Category::getSortOrder));
        return buildTree(categories, 0L);
    }

    public String getCategoryName(Long categoryId) {
        if (categoryId == null) return null;
        Category category = categoryMapper.selectById(categoryId);
        return category != null ? category.getCategoryName() : null;
    }

    public CategoryTreeDTO save(CategorySaveDTO dto) {
        Category category = new Category();
        category.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        category.setCategoryType(dto.getCategoryType());
        category.setCategoryName(dto.getCategoryName());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        categoryMapper.insert(category);
        return toDTO(category);
    }

    public CategoryTreeDTO update(Long id, CategorySaveDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) return null;
        if (dto.getCategoryName() != null) category.setCategoryName(dto.getCategoryName());
        if (dto.getParentId() != null) category.setParentId(dto.getParentId());
        if (dto.getSortOrder() != null) category.setSortOrder(dto.getSortOrder());
        categoryMapper.updateById(category);
        return toDTO(category);
    }

    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }

    private List<CategoryTreeDTO> buildTree(List<Category> all, Long parentId) {
        return all.stream()
                .filter(c -> Objects.equals(c.getParentId(), parentId))
                .map(c -> {
                    CategoryTreeDTO dto = toDTO(c);
                    dto.setChildren(buildTree(all, c.getId()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private CategoryTreeDTO toDTO(Category c) {
        CategoryTreeDTO dto = new CategoryTreeDTO();
        dto.setId(c.getId());
        dto.setParentId(c.getParentId());
        dto.setCategoryType(c.getCategoryType());
        dto.setCategoryName(c.getCategoryName());
        dto.setSortOrder(c.getSortOrder());
        return dto;
    }
}
