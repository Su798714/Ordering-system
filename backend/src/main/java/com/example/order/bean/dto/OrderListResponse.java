package com.example.order.bean.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class OrderListResponse {
    private List<OrderListItem> list;
    private Integer last_id;

    @Data
    @Builder
    public static class OrderListItem {
        private Integer id;
        private String first_food_name;
        private Integer number;
        private BigDecimal price;
        private Boolean is_taken;
        private Boolean is_pay;
        private String create_time;
    }
}
