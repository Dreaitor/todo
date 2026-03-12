package com.zhang.server.repository;

import com.zhang.server.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUserIdAndIsDeletedFalseOrderBySortOrderAsc(Long userId);

    Optional<Category> findByIdAndUserIdAndIsDeletedFalse(Long id, Long userId);

    @Query("SELECT COALESCE(MAX(c.sortOrder), 0) FROM Category c WHERE c.userId = :userId AND c.isDeleted = false")
    Integer findMaxSortOrderByUserId(@Param("userId") Long userId);
}
