package com.example.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.order.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("SELECT * FROM user WHERE openid = #{openid} LIMIT 1")
    User findByOpenid(@Param("openid") String openid);

    /**
     * 累加消费金额，仅在订单首次支付成功时调用。
     */
    @Update("UPDATE user SET price = COALESCE(price, 0) + #{amount} WHERE id = #{userId}")
    int addConsumption(@Param("userId") Integer userId, @Param("amount") BigDecimal amount);
}
