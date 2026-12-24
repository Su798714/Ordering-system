package com.example.order.bean.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class RecordResponse {
    private List<RecordItem> list;

    @Data
    @Builder
    public static class RecordItem {
        private Integer id;
        private BigDecimal price;
        private String pay_time;
        private String first_food_name;
    }
}
