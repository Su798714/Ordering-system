package com.example.order.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;
import com.example.order.entity.Setting;

@Mapper
public interface SettingMapper extends BaseMapper<Setting> {

    @Select("SELECT * FROM setting")
    List<Setting> selectAll();
}