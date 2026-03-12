package com.zhang.server.controller;

import com.zhang.server.dto.request.CategoryRequest;
import com.zhang.server.dto.request.SortRequest;
import com.zhang.server.dto.response.ApiResponse;
import com.zhang.server.entity.Category;
import com.zhang.server.service.CategoryService;
import com.zhang.server.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ApiResponse<List<Category>> list() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(categoryService.listByUser(userId));
    }

    @PostMapping
    public ApiResponse<Category> create(@Valid @RequestBody CategoryRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(categoryService.create(userId, request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Category> update(@PathVariable Long id,
                                        @Valid @RequestBody CategoryRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(categoryService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        categoryService.delete(userId, id);
        return ApiResponse.success();
    }

    @PutMapping("/sort")
    public ApiResponse<Void> updateSort(@Valid @RequestBody SortRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        categoryService.updateSort(userId, request);
        return ApiResponse.success();
    }
}
