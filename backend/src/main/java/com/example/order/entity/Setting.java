package com.example.order.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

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
public class Setting implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("name")
    private String name;

    private String value;
}
