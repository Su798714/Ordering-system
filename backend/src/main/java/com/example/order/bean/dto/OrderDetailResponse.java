package com.example.order.bean.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class OrderDetailResponse {
    private Integer id;
    private BigDecimal price;
    private BigDecimal promotion;
    private Integer number;
    private Boolean is_pay;
    private Boolean is_taken;
    private String comment;
    private String code;
    private String sn;
    private String create_time;
    private String pay_time;
    private String taken_time;
    private Integer diner_count;
    private List<OrderFoodItem> order_food;

    @Data
    @Builder
    public static class OrderFoodItem {
        private Integer id;
        private Integer food_id;
        private String name;
        private String image_url;
        private Integer number;
        private BigDecimal price;
    }
}
