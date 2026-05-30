package com.sky.controller.user;

import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("userShop")
@Slf4j
@RequestMapping("/user")
public class shopController {
    @Autowired
    private RedisTemplate redisTemplate;
    @GetMapping("/shop/status")
    public Result<Integer> getStatus(){
        Integer status = (Integer) redisTemplate.opsForValue().get("shop_status");
        log.info("店铺营业状态为：{}",status==1?"营业中":"打烊了");
        return Result.success(status);
    }
}
