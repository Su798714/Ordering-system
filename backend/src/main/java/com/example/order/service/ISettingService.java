package com.example.order.service;

import com.example.order.bean.dto.Promotion;
import com.example.order.entity.Setting;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.order.entity.dto.SettingDto;

import java.math.BigDecimal;
import java.util.List;

public interface ISettingService extends IService<Setting> {
    SettingDto getSettingDto();

    /**
     * 读取 setting.promotion 中的满减规则。
     */
    List<Promotion> getPromotions();

    /**
     * 按订单商品原价计算可用的最大满减金额。
     */
    BigDecimal calculateDiscount(BigDecimal subtotal);
}
