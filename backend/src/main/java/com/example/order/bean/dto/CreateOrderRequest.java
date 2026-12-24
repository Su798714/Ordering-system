package com.example.order.bean.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderRequest {
    private List<OrderItem> order;

    @Data
    public static class OrderItem {
        private Integer id;
        private String name;
        private BigDecimal price;
        private Integer number;
    }
}
