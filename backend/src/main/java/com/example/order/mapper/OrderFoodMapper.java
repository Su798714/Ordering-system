package com.example.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.order.entity.OrderFood;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Baomidou
 * @since 2026-06-14
 */
@Mapper
public interface OrderFoodMapper extends BaseMapper<OrderFood> {

    /**
     * 订单列表中展示的首个菜品名称。
     */
    @Select("SELECT f.name FROM order_food oi JOIN food f ON f.id = oi.food_id " +
            "WHERE oi.order_id = #{orderId} ORDER BY oi.id ASC LIMIT 1")
    String findFirstFoodName(@Param("orderId") Integer orderId);
}
