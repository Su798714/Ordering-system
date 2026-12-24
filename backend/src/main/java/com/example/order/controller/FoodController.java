package com.example.order.controller;

import com.example.order.bean.dto.CommentOrderRequest;
import com.example.order.bean.dto.CreateOrderRequest;
import com.example.order.bean.dto.FoodListResponse;
import com.example.order.bean.dto.HomeResponse;
import com.example.order.bean.dto.OrderDetailResponse;
import com.example.order.bean.dto.OrderIdRequest;
import com.example.order.bean.dto.OrderListResponse;
import com.example.order.bean.dto.RecordResponse;
import com.example.order.entity.User;
import com.example.order.entity.dto.SettingDto;
import com.example.order.service.IFoodService;
import com.example.order.service.ISettingService;
import com.example.order.tool.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/food")
public class FoodController {

    private final IFoodService foodService;
    private final ISettingService settingService;

    public FoodController(IFoodService foodService, ISettingService settingService) {
        this.foodService = foodService;
        this.settingService = settingService;
    }

    /**
     * 首页轮播图、广告图、分类图。登录后才能读取。
     */
    @GetMapping("/index")
    public HomeResponse index(HttpServletRequest request) {
        User user = SessionUtils.getCurrentUser(request);
        if (user == null) {
            return HomeResponse.builder().build();
        }
        SettingDto settings = settingService.getSettingDto();
        return HomeResponse.builder()
                .img_ad(settings.getImg_ad())
                .img_category(settings.getImg_category())
                .img_swiper(settings.getImg_swiper())
                .promotion(settingService.getPromotions())
                .build();
    }

    /**
     * 分类及菜品列表，附带满减规则。
     */
    @GetMapping("/list")
    public FoodListResponse list() {
        return foodService.getFoodList();
    }

    /**
     * 当前用户的消费记录（只包含已支付订单）。
     */
    @GetMapping("/record")
    public RecordResponse record(HttpServletRequest request) {
        return foodService.getRecord(SessionUtils.requireUser(request).getId());
    }

    /**
     * 当前用户的订单分页列表，按订单 id 倒序游标分页。
     */
    @GetMapping("/orderlist")
    public OrderListResponse orderList(
            @RequestParam(value = "last_id", defaultValue = "0") int lastId,
            @RequestParam(value = "row", defaultValue = "10") int row,
            HttpServletRequest request) {
        return foodService.getOrderList(SessionUtils.requireUser(request).getId(), lastId, row);
    }

    @PostMapping("/createOrder")
    public Map<String, Object> createOrder(@RequestBody CreateOrderRequest body,
                                           HttpServletRequest request) {
        int orderId = foodService.createOrder(body, SessionUtils.requireUser(request).getId());
        return Map.of("order_id", orderId);
    }

    @PostMapping("/getOrderById")
    public OrderDetailResponse getOrderById(@RequestBody OrderIdRequest body,
                                            HttpServletRequest request) {
        int orderId = requireOrderId(body);
        return foodService.getOrderDetail(orderId, SessionUtils.requireUser(request).getId());
    }

    @PostMapping("/commentOrder")
    public Map<String, Object> commentOrder(@RequestBody CommentOrderRequest body,
                                            HttpServletRequest request) {
        if (body == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少订单信息");
        }
        int orderId = requireOrderId(body.getId());
        foodService.updateComment(orderId, SessionUtils.requireUser(request).getId(), body.getComment());
        return Map.of("success", true);
    }

    @PostMapping("/pay")
    public Map<String, Object> pay(@RequestBody OrderIdRequest body,
                                   HttpServletRequest request) {
        int orderId = requireOrderId(body);
        foodService.payOrder(orderId, SessionUtils.requireUser(request).getId());
        return Map.of("success", true);
    }

    private int requireOrderId(OrderIdRequest request) {
        if (request == null || request.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少订单 ID");
        }
        return request.getId();
    }

    private int requireOrderId(Integer orderId) {
        if (orderId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少订单 ID");
        }
        return orderId;
    }
}
