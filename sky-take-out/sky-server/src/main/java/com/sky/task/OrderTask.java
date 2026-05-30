package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;
    //每分钟把超时未支付的订单取消
    @Scheduled(cron = "0 * * * * ?")
    private void timeOutOrer(){
        log.info("处理超时未支付订单", LocalDateTime.now());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
        List<Orders> list=orderMapper.getOrderByStatusAndTime(Orders.PENDING_PAYMENT,time);
        if(list!=null&&list.size()>0){
            for (Orders order : list) {
                order.setStatus((Orders.CANCELLED));
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason("订单超时，自动取消");
                orderMapper.update(order);
            }
        }
    }
    //每天定时把前一天派送中的订单改为已送达
    @Scheduled(cron = "0 0 1 * * ?")
    private void processDeliveryOrder(){
        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> list = orderMapper.getOrderByStatusAndTime(Orders.DELIVERY_IN_PROGRESS, time);
        if(list!=null&&list.size()>0){
            for (Orders order : list) {
                order.setStatus(Orders.COMPLETED);
                orderMapper.update(order);
            }
        }
    }
}
