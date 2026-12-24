package com.example.order.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.order.bean.dto.Promotion;
import com.example.order.entity.Setting;
import com.example.order.entity.dto.SettingDto;
import com.example.order.mapper.SettingMapper;
import com.example.order.service.ISettingService;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class SettingServiceImpl extends ServiceImpl<SettingMapper, Setting> implements ISettingService {

    private static final Gson GSON = new Gson();
    private static final Type PROMOTION_LIST_TYPE = new TypeToken<List<Promotion>>() {}.getType();

    @Autowired
    private SettingMapper settingMapper;

    @Value("${host}")
    private String host;//注入application中的host

    public SettingDto getSettingDto(){
        //list()方法为Mybatis-plus从Mybatis进行扩展的功能，表示查询setting表的全部记录
        List<Setting> settings= this.list();
        return SettingDto.toSettingDto(settings,host);
    }

    @Override
    public List<Promotion> getPromotions() {
        Setting setting = this.getById("promotion");
        if (setting == null || setting.getValue() == null || setting.getValue().isBlank()) {
            return List.of();
        }
        try {
            List<Promotion> promotions = GSON.fromJson(setting.getValue(), PROMOTION_LIST_TYPE);
            if (promotions == null) {
                return List.of();
            }
            return promotions.stream()
                    .filter(p -> p != null && p.getK() != null && p.getV() != null)
                    .filter(p -> p.getK().signum() >= 0 && p.getV().signum() > 0)
                    .toList();
        } catch (JsonSyntaxException e) {
            // 配置写错时不阻止点餐接口启动，按无满减处理。
            return List.of();
        }
    }

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal) {
        if (subtotal == null) {
            return BigDecimal.ZERO;
        }
        return getPromotions().stream()
                .filter(p -> subtotal.compareTo(p.getK()) >= 0)
                .map(Promotion::getV)
                .filter(v -> v.compareTo(subtotal) <= 0)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
    }
}
