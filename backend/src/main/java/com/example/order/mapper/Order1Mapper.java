package com.example.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.order.entity.Order1;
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
public interface Order1Mapper extends BaseMapper<Order1> {

    /**
     * 锁定订单行，防止重复支付或并发支付。
     */
    @Select("SELECT * FROM order1 WHERE id = #{id} FOR UPDATE")
    Order1 selectByIdForUpdate(@Param("id") Integer id);
}
