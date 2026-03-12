package com.zhang.server.service;

import com.zhang.server.dto.request.SortRequest;
import com.zhang.server.dto.request.TodoRequest;
import com.zhang.server.entity.Todo;
import com.zhang.server.exception.BusinessException;
import com.zhang.server.repository.CategoryRepository;
import com.zhang.server.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final CategoryRepository categoryRepository;

    /**
     * 查询某分类下的所有待办
     */
    public List<Todo> listByCategory(Long userId, Long categoryId) {
        return todoRepository
                .findByUserIdAndCategoryIdAndIsDeletedFalseOrderBySortOrderAsc(userId, categoryId);
    }

    /**
     * 查询用户所有待办（可按状态筛选）
     */
    public List<Todo> listAll(Long userId, Integer status) {
        if (status != null) {
            return todoRepository
                    .findByUserIdAndStatusAndIsDeletedFalseOrderBySortOrderAsc(userId, status);
        }
        return todoRepository.findByUserIdAndIsDeletedFalseOrderBySortOrderAsc(userId);
    }

    /**
     * 获取单个待办详情
     */
    public Todo getById(Long userId, Long todoId) {
        return todoRepository.findByIdAndUserIdAndIsDeletedFalse(todoId, userId)
                .orElseThrow(() -> new BusinessException("待办不存在"));
    }

    /**
     * 创建待办
     */
    public Todo create(Long userId, TodoRequest request) {
        // 验证分类存在且属于当前用户
        categoryRepository.findByIdAndUserIdAndIsDeletedFalse(request.getCategoryId(), userId)
                .orElseThrow(() -> new BusinessException("分类不存在"));

        Integer maxSort = todoRepository.findMaxSortOrder(userId, request.getCategoryId());

        Todo todo = Todo.builder()
                .userId(userId)
                .categoryId(request.getCategoryId())
                .title(request.getTitle())
                .description(request.getDescription())
                .deadline(request.getDeadline())
                .sortOrder(maxSort + 1)
                .build();

        return todoRepository.save(todo);
    }

    /**
     * 更新待办
     */
    public Todo update(Long userId, Long todoId, TodoRequest request) {
        Todo todo = todoRepository.findByIdAndUserIdAndIsDeletedFalse(todoId, userId)
                .orElseThrow(() -> new BusinessException("待办不存在"));

        // 如果更换了分类，验证新分类存在
        if (!todo.getCategoryId().equals(request.getCategoryId())) {
            categoryRepository.findByIdAndUserIdAndIsDeletedFalse(request.getCategoryId(), userId)
                    .orElseThrow(() -> new BusinessException("目标分类不存在"));
            todo.setCategoryId(request.getCategoryId());
        }

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setDeadline(request.getDeadline());

        return todoRepository.save(todo);
    }

    /**
     * 切换完成状态
     */
    public Todo toggleStatus(Long userId, Long todoId) {
        Todo todo = todoRepository.findByIdAndUserIdAndIsDeletedFalse(todoId, userId)
                .orElseThrow(() -> new BusinessException("待办不存在"));

        todo.setStatus(todo.getStatus() == 0 ? 1 : 0);
        return todoRepository.save(todo);
    }

    /**
     * 软删除待办
     */
    public void delete(Long userId, Long todoId) {
        Todo todo = todoRepository.findByIdAndUserIdAndIsDeletedFalse(todoId, userId)
                .orElseThrow(() -> new BusinessException("待办不存在"));

        todo.setIsDeleted(true);
        todoRepository.save(todo);
    }

    /**
     * 批量更新排序（拖拽排序）
     */
    @Transactional
    public void updateSort(Long userId, SortRequest request) {
        for (SortRequest.SortItem item : request.getItems()) {
            Todo todo = todoRepository.findByIdAndUserIdAndIsDeletedFalse(item.getId(), userId)
                    .orElseThrow(() -> new BusinessException("待办不存在: " + item.getId()));

            todo.setSortOrder(item.getSortOrder());
            todoRepository.save(todo);
        }
    }
}