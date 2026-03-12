package com.zhang.server.service;

import com.zhang.server.dto.request.CategoryRequest;
import com.zhang.server.dto.request.SortRequest;
import com.zhang.server.entity.Category;
import com.zhang.server.exception.BusinessException;
import com.zhang.server.repository.CategoryRepository;
import com.zhang.server.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TodoRepository todoRepository;

    /**
     * 获取当前用户所有分类
     */
    public List<Category> listByUser(Long userId) {
        return categoryRepository.findByUserIdAndIsDeletedFalseOrderBySortOrderAsc(userId);
    }

    /**
     * 创建分类
     */
    public Category create(Long userId, CategoryRequest request) {
        Integer maxSort = categoryRepository.findMaxSortOrderByUserId(userId);

        Category category = Category.builder()
                .userId(userId)
                .name(request.getName())
                .sortOrder(maxSort + 1)
                .build();

        return categoryRepository.save(category);
    }

    /**
     * 更新分类名称
     */
    public Category update(Long userId, Long categoryId, CategoryRequest request) {
        Category category = categoryRepository
                .findByIdAndUserIdAndIsDeletedFalse(categoryId, userId)
                .orElseThrow(() -> new BusinessException("分类不存在"));

        category.setName(request.getName());
        return categoryRepository.save(category);
    }

    /**
     * 软删除分类（同时软删除其下所有待办）
     */
    @Transactional
    public void delete(Long userId, Long categoryId) {
        Category category = categoryRepository
                .findByIdAndUserIdAndIsDeletedFalse(categoryId, userId)
                .orElseThrow(() -> new BusinessException("分类不存在"));

        category.setIsDeleted(true);
        categoryRepository.save(category);

        // 同时软删除该分类下的所有待办
        todoRepository.softDeleteByCategoryId(categoryId, userId);
    }

    /**
     * 批量更新排序（拖拽排序）
     */
    @Transactional
    public void updateSort(Long userId, SortRequest request) {
        for (SortRequest.SortItem item : request.getItems()) {
            Category category = categoryRepository
                    .findByIdAndUserIdAndIsDeletedFalse(item.getId(), userId)
                    .orElseThrow(() -> new BusinessException("分类不存在: " + item.getId()));

            category.setSortOrder(item.getSortOrder());
            categoryRepository.save(category);
        }
    }
}