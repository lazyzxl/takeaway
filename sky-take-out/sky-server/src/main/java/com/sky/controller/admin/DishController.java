package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Api(tags = "菜品相关接口")
@RequestMapping ("/admin/dish")
@RestController
@Slf4j
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<Dish>> list(Long categoryId){
        List<Dish> list = dishService.list(categoryId);
        return Result.success(list);
    }
    @PostMapping("/status/{status}")
    @ApiOperation("菜品起售停售")
    public Result<String> startOrStop(@PathVariable Integer status, Long id){
        dishService.startOrStop(status,id);
        return Result.success();
    }
    @PostMapping
    public Result save(@RequestBody DishDTO dishdto) {
        log.info("新增菜品{}", dishdto);
        dishService.save(dishdto);
        String key="dish_"+dishdto.getCategoryId();
        redisTemplate.delete(key);

        return Result.success();
    }
    @GetMapping("/page")
    @ApiOperation(value = "菜品分页查询")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO) {
        PageResult pr=dishService.page(dishPageQueryDTO);
        return Result.success(pr);
    }

    @DeleteMapping
    @ApiOperation(value = "批量删除菜品")
    public Result delete(@RequestParam List<Long> ids) {
        log.info("菜品批量删除{}",ids);
        dishService.delete(ids);
        String key="dish_*";
        Set keys = redisTemplate.keys(key);
        redisTemplate.delete(keys);
        return Result.success();
    }

    @ApiOperation(value = "菜品详细信息回显")
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        log.info("查询{}信息",id);
        DishVO dishVO=dishService.getdishWithFlavorById(id);
        return Result.success(dishVO);
    }
    @ApiOperation(value = "修改信息")
    @PutMapping
    public Result update(@RequestBody DishDTO dishDTO) {
        dishService.update(dishDTO);
        String key="dish_*";
        Set keys = redisTemplate.keys(key);
        redisTemplate.delete(keys);
        return Result.success();
    }
    private void deleteCache(String pattern){
        Set<String> keys = redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }
}
