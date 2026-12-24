package com.example.order.bean.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class FoodListResponse {
    private List<CategoryItem> list;
    private List<Promotion> promotion;

    @Data
    @Builder
    public static class CategoryItem {
        private Integer id;
        private String name;
        private List<FoodItem> food;
    }

    @Data
    @Builder
    public static class FoodItem {
        private Integer id;
        private String name;
        private BigDecimal price;
        private String image_url;
        private Integer remaining;
    }
}
