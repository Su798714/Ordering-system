package com.example.order.service;

import com.example.order.bean.dto.CreateOrderRequest;
import com.example.order.bean.dto.FoodListResponse;
import com.example.order.bean.dto.OrderDetailResponse;
import com.example.order.bean.dto.OrderListResponse;
import com.example.order.bean.dto.RecordResponse;
import com.example.order.entity.Food;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Baomidou
 * @since 2026-06-14
 */
public interface IFoodService extends IService<Food> {

    FoodListResponse getFoodList();

    int createOrder(CreateOrderRequest request, int userId);

    OrderListResponse getOrderList(int userId, int lastId, int row);

    OrderDetailResponse getOrderDetail(int orderId, int userId);

    RecordResponse getRecord(int userId);

    void updateComment(int orderId, int userId, String comment);

    void payOrder(int orderId, int userId);
}
