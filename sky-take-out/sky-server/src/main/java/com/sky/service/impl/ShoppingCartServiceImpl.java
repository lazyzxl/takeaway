package com.sky.service.impl;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.DishService;
import com.sky.service.SetmealService;
import com.sky.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper  setmealMapper;

    @Override
    public void add(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shopCart = new ShoppingCart();
        Long userId = BaseContext.getCurrentId();
        BeanUtils.copyProperties(shoppingCartDTO,shopCart);
        shopCart.setUserId(userId);
        List<ShoppingCart> list = shoppingCartMapper.list(shopCart);
        if(list!=null&&list.size()>0){
            ShoppingCart shoppingCart = list.get(0);
            shoppingCart.setNumber(shoppingCart.getNumber()+1);
            shoppingCartMapper.updateNumber(shoppingCart);
        }else{
            Long dishId = shopCart.getDishId();
            if (dishId != null) {
                Dish dish = dishMapper.getById(dishId);
                shopCart.setAmount(dish.getPrice());
                shopCart.setImage(shopCart.getImage());
                shopCart.setName(dish.getName());
            }else{
                Long id = shopCart.getSetmealId();
                Setmeal setmeal = setmealMapper.getById(id);
                shopCart.setAmount(setmeal.getPrice());
                shopCart.setImage(setmeal.getImage());
                shopCart.setName(setmeal.getName());
            }
            shopCart.setNumber(1);
            shopCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.insert(shopCart);
        }

    }

    @Override
    public List<ShoppingCart> showCart() {
        Long userId = BaseContext.getCurrentId();
        ShoppingCart cart = ShoppingCart.builder().userId(userId).build();
        List<ShoppingCart> list = shoppingCartMapper.list(cart);
        return list;
    }

    @Override
    public void delete() {
        Long userId = BaseContext.getCurrentId();
        shoppingCartMapper.delete(userId);
    }

    @Override
    public void subShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        Long userId = BaseContext.getCurrentId();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        if(list!=null&&list.size()>0){
            ShoppingCart cart = list.get(0);
            if(cart.getNumber()>1){
                cart.setNumber(cart.getNumber()-1);
                shoppingCartMapper.updateNumber(cart);
            }else{
                shoppingCartMapper.deleteById(cart.getId());
            }
        }
    }
}
