package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class WorkspcaeServiceImpl implements WorkspaceService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;
    @Override
    public BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end) {
//        private Double turnover;//营业额
//        private Integer validOrderCount;//有效订单数
//        private Double orderCompletionRate;//订单完成率
//        private Double unitPrice;//平均客单价
//        private Integer newUsers;//新增用户数
        Map map = new HashMap();
        map.put("beginTime", begin);
        map.put("endTime", end);
        Double turnover = orderMapper.sumByTime(map);
        Integer newUsers = userMapper.countByTime(map);
        Integer allOrder = orderMapper.getCountByMap(map);
        map.put("status", Orders.COMPLETED);
        Integer validOrderCount = orderMapper.getCountByMap(map);
        Double unitprice=turnover/validOrderCount;
        Double orderCompleteRate=validOrderCount.doubleValue()/unitprice;
        return BusinessDataVO.builder()
                .orderCompletionRate(orderCompleteRate)
                .unitPrice(unitprice)
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .newUsers(newUsers)
                .build();
    }

    @Override
    public OrderOverViewVO getOrderOverView() {
        LocalDate now = LocalDate.now();
        LocalDateTime begin = now.atTime(LocalTime.MIN);
        LocalDateTime end = now.atTime(LocalTime.MAX);
        Map map = new HashMap();
        map.put("beginTime", begin);
        map.put("endTime", end);
        Integer allorder = orderMapper.getCountByMap(map);
        map.put("status", Orders.COMPLETED);
        Integer complete = orderMapper.getCountByMap(map);
        map.put("status", Orders.CANCELLED);
        Integer cancel = orderMapper.getCountByMap(map);
        map.put("status", Orders.CONFIRMED);
        Integer confirm = orderMapper.getCountByMap(map);
        map.put("status",Orders.PAID);
        Integer pay = orderMapper.getCountByMap(map);
        return OrderOverViewVO.builder()
                .allOrders(allorder)
                .cancelledOrders(cancel)
                .completedOrders(complete)
                .deliveredOrders(confirm)
                .waitingOrders(pay)
                .build();
    }

    @Override
    public DishOverViewVO getDishOverView() {
        Integer stop = dishMapper.getCouunt(0);
        Integer couunt = dishMapper.getCouunt(1);
        return DishOverViewVO.builder()
                .discontinued(stop)
                .sold(couunt).build();
    }

    @Override
    public SetmealOverViewVO getSetmealOverView() {
        Map map=new HashMap();
        map.put("status",0);
        Integer stop = setmealMapper.countByMap(map);
        map.put("status",1);
        Integer couunt = setmealMapper.countByMap(map);
        return SetmealOverViewVO.builder()
                .discontinued(stop)
                .sold(couunt).build();
    }
}
