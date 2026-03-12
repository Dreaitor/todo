package com.zhang.server.controller;

import com.zhang.server.dto.request.SortRequest;
import com.zhang.server.dto.request.TodoRequest;
import com.zhang.server.dto.response.ApiResponse;
import com.zhang.server.entity.Todo;
import com.zhang.server.service.TodoService;
import com.zhang.server.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "待办事项管理")
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    /**
     * 获取所有待办（可选 status 筛选 & categoryId 筛选）
     */
    @Operation(summary = "获取所有待办（支持分类、状态筛选）")
    @GetMapping
    public ApiResponse<List<Todo>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {

        Long userId = SecurityUtil.getCurrentUserId();

        if (categoryId != null) {
            return ApiResponse.success(todoService.listByCategory(userId, categoryId));
        }
        return ApiResponse.success(todoService.listAll(userId, status));
    }

    /**
     * 获取单个待办
     */
    @Operation(summary = "获取单个待办详情")
    @GetMapping("/{id}")
    public ApiResponse<Todo> getById(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(todoService.getById(userId, id));
    }

    /**
     * 创建待办
     */
    @PostMapping
    public ApiResponse<Todo> create(@Valid @RequestBody TodoRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(todoService.create(userId, request));
    }

    /**
     * 更新待办
     */
    @PutMapping("/{id}")
    public ApiResponse<Todo> update(@PathVariable Long id,
                                    @Valid @RequestBody TodoRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(todoService.update(userId, id, request));
    }

    /**
     * 切换完成状态
     */
    @PatchMapping("/{id}/toggle")
    public ApiResponse<Todo> toggleStatus(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(todoService.toggleStatus(userId, id));
    }

    /**
     * 删除待办（软删除）
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        todoService.delete(userId, id);
        return ApiResponse.success();
    }

    /**
     * 批量更新排序（拖拽排序）
     */
    @PutMapping("/sort")
    public ApiResponse<Void> updateSort(@Valid @RequestBody SortRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        todoService.updateSort(userId, request);
        return ApiResponse.success();
    }
}
