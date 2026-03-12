package com.zhang.server.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SortRequest {

    @NotNull(message = "排序列表不能为空")
    private List<SortItem> items;

    @Data
    public static class SortItem {
        @NotNull
        private Long id;
        @NotNull
        private Integer sortOrder;
    }
}