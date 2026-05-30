package com.sky.controller.admin;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("adminShop")
@RequestMapping("/admin/shop")
@Slf4j
public class shopController {
    @Autowired
    private RedisTemplate redisTemplate;
    @PutMapping("/{status}")
    public Result setStatus(@PathVariable("status") Integer status) {
        redisTemplate.opsForValue().set("status", status);
        log.info("店铺的营业状态{}",status==1?"营业中 ":"打烊了");
        return Result.success();
    }
    @GetMapping("/status")
    public Result<Integer> getStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get("status");
        if(status==null){
            status = 0;
        }
        log.info("店铺的营业状态为：{}",status==1?"营业中":"打烊了");
        return Result.success(status);
    }
}
