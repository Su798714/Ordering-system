package com.example.order.entity.dto;

import com.example.order.entity.Setting;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.Data;

import java.lang.reflect.Type;
import java.util.List;

@Data
public class SettingDto {
    private String appid;
    private String appsecret;
    private String img_ad;
    private List<String> img_category;
    private List<String> img_swiper;
    private String promotion;

    private static final Gson gson = new Gson();

    static public SettingDto toSettingDto(List<Setting> settings, String host) {
        SettingDto settingDto = new SettingDto();

        for (Setting setting : settings) {
            String name = setting.getName();
            String value = setting.getValue();
            switch (name) {
                case "appid":
                    settingDto.setAppid(value);
                    break;
                case "appsecret":
                    settingDto.setAppsecret(value);
                    break;
                case "img_ad":
                    settingDto.setImg_ad(host + value);
                    break;
                case "img_category":
                    List<String> categoryList = parseJsonList(value);
                    categoryList.replaceAll(s -> host + s);
                    settingDto.setImg_category(categoryList);
                    break;
                case "img_swiper":
                    List<String> swiperList = parseJsonList(value);
                    swiperList.replaceAll(s -> host + s);
                    settingDto.setImg_swiper(swiperList);
                    break;
                case "promotion":
                    settingDto.setPromotion(value);
                    break;
            }
        }
        return settingDto;
    }


    private static List<String> parseJsonList(String jsonStr) {
        Type listType = new TypeToken<List<String>>() {}.getType();
        return gson.fromJson(jsonStr, listType);
    }
}