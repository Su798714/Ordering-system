package com.example.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.order.bean.dto.CreateOrderRequest;
import com.example.order.bean.dto.FoodListResponse;
import com.example.order.bean.dto.OrderDetailResponse;
import com.example.order.bean.dto.OrderListResponse;
import com.example.order.bean.dto.RecordResponse;
import com.example.order.entity.Category;
import com.example.order.entity.Food;
import com.example.order.entity.Order1;
import com.example.order.entity.OrderFood;
import com.example.order.mapper.CategoryMapper;
import com.example.order.mapper.FoodMapper;
import com.example.order.mapper.Order1Mapper;
import com.example.order.mapper.OrderFoodMapper;
import com.example.order.mapper.UserMapper;
import com.example.order.service.IFoodService;
import com.example.order.service.ISettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * 菜品浏览、下单、支付和消费记录的全部业务逻辑。
 */
@Service
public class FoodServiceImpl extends ServiceImpl<FoodMapper, Food> implements IFoodService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CategoryMapper categoryMapper;
    private final Order1Mapper order1Mapper;
    private final OrderFoodMapper orderFoodMapper;
    private final UserMapper userMapper;
    private final ISettingService settingService;
    private final String host;

    public FoodServiceImpl(CategoryMapper categoryMapper,
                           Order1Mapper order1Mapper,
                           OrderFoodMapper orderFoodMapper,
                           UserMapper userMapper,
                           ISettingService settingService,
                           @Value("${host}") String host) {
        this.categoryMapper = categoryMapper;
        this.order1Mapper = order1Mapper;
        this.orderFoodMapper = orderFoodMapper;
        this.userMapper = userMapper;
        this.settingService = settingService;
        this.host = host;
    }

    @Override
    public FoodListResponse getFoodList() {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSort)
                        .orderByAsc(Category::getId));
        List<Food> foods = baseMapper.selectList(
                new LambdaQueryWrapper<Food>()
                        .eq(Food::getStatus, (byte) 1)
                        .isNull(Food::getDeleteTime)
                        .gt(Food::getRemaining, 0)
                        .orderByAsc(Food::getId));

        Map<Integer, List<FoodListResponse.FoodItem>> foodsByCategory = new LinkedHashMap<>();
        for (Food food : foods) {
            foodsByCategory.computeIfAbsent(food.getCategoryId(), key -> new ArrayList<>())
                    .add(toFoodItem(food));
        }

        List<FoodListResponse.CategoryItem> list = new ArrayList<>();
        for (Category category : categories) {
            List<FoodListResponse.FoodItem> items = foodsByCategory.get(category.getId());
            if (items != null && !items.isEmpty()) {
                list.add(FoodListResponse.CategoryItem.builder()
                        .id(category.getId())
                        .name(category.getName())
                        .food(items)
                        .build());
            }
        }

        return FoodListResponse.builder()
                .list(list)
                .promotion(settingService.getPromotions())
                .build();
    }

    @Override
    @Transactional
    public int createOrder(CreateOrderRequest request, int userId) {
        if (request == null || request.getOrder() == null || request.getOrder().isEmpty()) {
            throw badRequest("购物车为空，无法下单");
        }

        // 客户端只提供菜品编号和数量；名称、单价、总价和优惠均由服务端重新计算。
        TreeMap<Integer, Integer> quantities = new TreeMap<>();
        for (CreateOrderRequest.OrderItem item : request.getOrder()) {
            if (item == null || item.getId() == null || item.getNumber() == null
                    || item.getNumber() <= 0 || item.getNumber() > 999) {
                throw badRequest("订单商品数据不正确");
            }
            int quantity = quantities.getOrDefault(item.getId(), 0) + item.getNumber();
            if (quantity > 999) {
                throw badRequest("单个菜品购买数量过多");
            }
            quantities.put(item.getId(), quantity);
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        int totalNumber = 0;
        Map<Integer, BigDecimal> unitPrices = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
            int foodId = entry.getKey();
            int quantity = entry.getValue();
            Food food = baseMapper.selectById(foodId);
            if (food == null || food.getStatus() == null || food.getStatus() != 1
                    || food.getDeleteTime() != null || food.getRemaining() == null
                    || food.getRemaining() < quantity) {
                throw badRequest("菜品不存在、已下架或库存不足");
            }
            BigDecimal unitPrice = money(food.getPrice());
            subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            totalNumber += quantity;
            unitPrices.put(foodId, unitPrice);
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = settingService.calculateDiscount(subtotal).setScale(2, RoundingMode.HALF_UP);
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        BigDecimal payable = subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);

        Order1 order = new Order1();
        order.setUserId(userId);
        order.setPrice(payable);
        order.setPromotion(discount);
        order.setNumber(totalNumber);
        order.setIsPay((byte) 0);
        order.setIsTaken((byte) 0);
        order.setComment("");
        order.setCreateTime(LocalDateTime.now());
        order.setDinerCount(1);
        order1Mapper.insert(order);

        for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
            OrderFood line = new OrderFood();
            line.setOrderId(order.getId());
            line.setFoodId(entry.getKey());
            line.setNumber(entry.getValue());
            line.setPrice(unitPrices.get(entry.getKey()));
            orderFoodMapper.insert(line);
        }
        return order.getId();
    }

    @Override
    public OrderListResponse getOrderList(int userId, int lastId, int row) {
        int limit = row <= 0 ? 10 : Math.min(row, 50);
        LambdaQueryWrapper<Order1> query = new LambdaQueryWrapper<Order1>()
                .eq(Order1::getUserId, userId);
        if (lastId > 0) {
            query.lt(Order1::getId, lastId);
        }
        query.orderByDesc(Order1::getId).last("LIMIT " + limit);

        List<Order1> orders = order1Mapper.selectList(query);
        List<OrderListResponse.OrderListItem> list = new ArrayList<>();
        for (Order1 order : orders) {
            list.add(OrderListResponse.OrderListItem.builder()
                    .id(order.getId())
                    .first_food_name(firstFoodName(order.getId()))
                    .number(order.getNumber() == null ? 0 : order.getNumber())
                    .price(money(order.getPrice()))
                    .is_taken(isOne(order.getIsTaken()))
                    .is_pay(isOne(order.getIsPay()))
                    .create_time(formatTime(order.getCreateTime()))
                    .build());
        }
        int nextLastId = orders.isEmpty() ? Math.max(lastId, 0) : orders.get(orders.size() - 1).getId();
        return OrderListResponse.builder().list(list).last_id(nextLastId).build();
    }

    @Override
    public OrderDetailResponse getOrderDetail(int orderId, int userId) {
        Order1 order = getOwnedOrder(orderId, userId);
        List<OrderFood> lines = orderFoodMapper.selectList(
                new LambdaQueryWrapper<OrderFood>()
                        .eq(OrderFood::getOrderId, orderId)
                        .orderByAsc(OrderFood::getId));

        List<Integer> foodIds = lines.stream().map(OrderFood::getFoodId).distinct().toList();
        Map<Integer, Food> foodMap = new HashMap<>();
        if (!foodIds.isEmpty()) {
            for (Food food : baseMapper.selectList(
                    new LambdaQueryWrapper<Food>().in(Food::getId, foodIds))) {
                foodMap.put(food.getId(), food);
            }
        }

        List<OrderDetailResponse.OrderFoodItem> items = new ArrayList<>();
        for (OrderFood line : lines) {
            Food food = foodMap.get(line.getFoodId());
            items.add(OrderDetailResponse.OrderFoodItem.builder()
                    .id(line.getId())
                    .food_id(line.getFoodId())
                    .name(food == null ? "商品已删除" : food.getName())
                    .image_url(food == null ? "" : buildImageUrl(food.getImageUrl()))
                    .number(line.getNumber())
                    .price(money(line.getPrice()))
                    .build());
        }

        String suffix = String.format("%014d", order.getId());
        return OrderDetailResponse.builder()
                .id(order.getId())
                .price(money(order.getPrice()))
                .promotion(money(order.getPromotion()))
                .number(order.getNumber() == null ? 0 : order.getNumber())
                .is_pay(isOne(order.getIsPay()))
                .is_taken(isOne(order.getIsTaken()))
                .comment(order.getComment() == null ? "" : order.getComment())
                .code("A" + suffix)
                .sn("WX" + suffix)
                .create_time(formatTime(order.getCreateTime()))
                .pay_time(formatTime(order.getPayTime()))
                .taken_time(formatTime(order.getTakenTime()))
                .diner_count(order.getDinerCount() == null ? 1 : order.getDinerCount())
                .order_food(items)
                .build();
    }

    @Override
    public RecordResponse getRecord(int userId) {
        List<Order1> orders = order1Mapper.selectList(
                new LambdaQueryWrapper<Order1>()
                        .eq(Order1::getUserId, userId)
                        .eq(Order1::getIsPay, (byte) 1)
                        .isNotNull(Order1::getPayTime)
                        .orderByDesc(Order1::getPayTime)
                        .orderByDesc(Order1::getId));
        List<RecordResponse.RecordItem> list = new ArrayList<>();
        for (Order1 order : orders) {
            list.add(RecordResponse.RecordItem.builder()
                    .id(order.getId())
                    .price(money(order.getPrice()))
                    .pay_time(formatTime(order.getPayTime()))
                    .first_food_name(firstFoodName(order.getId()))
                    .build());
        }
        return RecordResponse.builder().list(list).build();
    }

    @Override
    public void updateComment(int orderId, int userId, String comment) {
        getOwnedOrder(orderId, userId);
        String normalized = comment == null ? "" : comment.trim();
        if (normalized.length() > 1000) {
            throw badRequest("备注不能超过 1000 个字");
        }
        Order1 patch = new Order1();
        patch.setId(orderId);
        patch.setComment(normalized);
        order1Mapper.updateById(patch);
    }

    @Override
    @Transactional
    public void payOrder(int orderId, int userId) {
        // 锁住订单，避免同一订单被两个请求同时支付，导致重复扣库存/累加消费。
        Order1 order = order1Mapper.selectByIdForUpdate(orderId);
        if (order == null || order.getUserId() == null || order.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在");
        }
        if (isOne(order.getIsPay())) {
            // 重试支付接口保持幂等。
            return;
        }

        List<OrderFood> lines = orderFoodMapper.selectList(
                new LambdaQueryWrapper<OrderFood>().eq(OrderFood::getOrderId, orderId));
        if (lines.isEmpty()) {
            throw badRequest("订单没有商品明细，无法支付");
        }
        for (OrderFood line : lines) {
            if (line.getFoodId() == null || line.getNumber() == null || line.getNumber() <= 0) {
                throw badRequest("订单商品数据不正确");
            }
            int updated = baseMapper.deductRemaining(line.getFoodId(), line.getNumber());
            if (updated == 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "菜品库存不足，支付失败");
            }
        }

        order.setIsPay((byte) 1);
        order.setPayTime(LocalDateTime.now());
        order1Mapper.updateById(order);
        userMapper.addConsumption(userId, money(order.getPrice()));
    }

    private Order1 getOwnedOrder(int orderId, int userId) {
        Order1 order = order1Mapper.selectById(orderId);
        if (order == null || order.getUserId() == null || order.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private String firstFoodName(Integer orderId) {
        String name = orderFoodMapper.findFirstFoodName(orderId);
        // 数据库里有少量 2024 年的历史订单已经找不到 order_food 明细，给出占位名称避免页面空白。
        return name == null || name.isBlank() ? "历史订单" : name;
    }

    private FoodListResponse.FoodItem toFoodItem(Food food) {
        return FoodListResponse.FoodItem.builder()
                .id(food.getId())
                .name(food.getName())
                .price(money(food.getPrice()))
                .image_url(buildImageUrl(food.getImageUrl()))
                .remaining(food.getRemaining())
                .build();
    }

    private String buildImageUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String value = raw.trim();
        String lower = value.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return value;
        }
        String base = host == null ? "" : host.trim();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (value.startsWith("/")) {
            return base + value;
        }
        if (value.startsWith("static/")) {
            return base + "/" + value;
        }
        return base + "/static/uploads/" + value;
    }

    private String formatTime(LocalDateTime time) {
        return time == null ? null : time.format(TIME_FORMATTER);
    }

    private BigDecimal money(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private boolean isOne(Byte value) {
        return value != null && value == 1;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
