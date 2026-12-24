package com.example.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author Baomidou
 * @since 2026-06-14
 */
@Getter
@Setter
@ToString
public class Order1 implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private BigDecimal price;

    private BigDecimal promotion;

    private Integer number;

    private Byte isPay;

    private Byte isTaken;

    private String comment;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    private LocalDateTime takenTime;

    /**
     * 就餐人数，数据库有该列但前端暂未使用。
     */
    private Integer dinerCount;
}
