package com.zhang.server.repository;

import com.zhang.server.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    // 查询某分类下所有待办
    List<Todo> findByUserIdAndCategoryIdAndIsDeletedFalseOrderBySortOrderAsc(
            Long userId, Long categoryId);

    // 查询用户所有待办
    List<Todo> findByUserIdAndIsDeletedFalseOrderBySortOrderAsc(Long userId);

    // 查询用户所有待办（按状态筛选）
    List<Todo> findByUserIdAndStatusAndIsDeletedFalseOrderBySortOrderAsc(
            Long userId, Integer status);

    // 查找单个待办（确认归属）
    Optional<Todo> findByIdAndUserIdAndIsDeletedFalse(Long id, Long userId);

    // 获取当前分类下最大排序号
    @Query("SELECT COALESCE(MAX(t.sortOrder), 0) FROM Todo t " +
            "WHERE t.userId = :userId AND t.categoryId = :categoryId AND t.isDeleted = false")
    Integer findMaxSortOrder(@Param("userId") Long userId, @Param("categoryId") Long categoryId);

    // 软删除某分类下的所有待办
    @Modifying
    @Query("UPDATE Todo t SET t.isDeleted = true WHERE t.categoryId = :categoryId AND t.userId = :userId")
    void softDeleteByCategoryId(@Param("categoryId") Long categoryId, @Param("userId") Long userId);
}
