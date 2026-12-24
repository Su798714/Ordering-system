package com.example.order.bean.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class HomeResponse {
    private String img_ad;
    private List<String> img_category;
    private List<String> img_swiper;
    private List<Promotion> promotion;
}
