package com.example.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.order.entity.Food;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Baomidou
 * @since 2026-06-14
 */
@Mapper
public interface FoodMapper extends BaseMapper<Food> {

    /**
     * 原子扣减库存：库存不足、已下架或已删除时不会更新任何行。
     */
    @Update("UPDATE food SET remaining = remaining - #{quantity} " +
            "WHERE id = #{foodId} AND remaining >= #{quantity} " +
            "AND status = 1 AND delete_time IS NULL")
    int deductRemaining(@Param("foodId") Integer foodId, @Param("quantity") Integer quantity);
}
