package com.youmiao.service.impl;

import com.youmiao.context.BaseContext;
import com.youmiao.dto.ShoppingCartDTO;
import com.youmiao.entity.Dish;
import com.youmiao.entity.Setmeal;
import com.youmiao.entity.ShoppingCart;
import com.youmiao.mapper.DishMapper;
import com.youmiao.mapper.SetmealMapper;
import com.youmiao.mapper.ShoppingCartMapper;
import com.youmiao.service.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    ShoppingCartMapper shoppingCartMapper;

    @Autowired
    DishMapper dishMapper;

    @Autowired
    SetmealMapper setmealMapper;



    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    @Override
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        /**
         * 逻辑
         * 1、判断当前加入到购物车的商品是否已经存在
         * 2、如果存在，则数量加一
         * 3、如果不存在，则需要插入数据到购物车表
         */

//        1、判断当前加入到购物车的商品是否已经存在
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        //获取当前用户id
        Long currentId = BaseContext.getCurrentId();
        shoppingCart.setUserId(currentId);

        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);

//        2、如果存在，则数量加一
        if (list != null && list.size() > 0){
            ShoppingCart cart=list.get(0);
            cart.setNumber(cart.getNumber() + 1);
            shoppingCartMapper.updateById(cart);
        }else {
//        3、如果不存在，则需要插入数据到购物车表
//           //判断加进来的是商品还是套餐
            Long dishId = shoppingCartDTO.getDishId();
            if (dishId != null){
                //本次添加的是商品
                Dish dish = dishMapper.getById(dishId);
                shoppingCart.setName(dish.getName());
                shoppingCart.setAmount(dish.getPrice());
                shoppingCart.setImage(dish.getImage());
//
//                shoppingCart.setNumber(1);
//                shoppingCart.setCreateTime(LocalDateTime.now());
            }else {
                //本次添加的是套餐
                Long setmealId = shoppingCartDTO.getSetmealId();

                Setmeal setmeal = setmealMapper.getById(setmealId);
                shoppingCart.setName(setmeal.getName());
                shoppingCart.setAmount(setmeal.getPrice());
                shoppingCart.setImage(setmeal.getImage());

            }

            shoppingCart.setNumber(1);
            shoppingCart.setCreateTime(LocalDateTime.now());

            shoppingCartMapper.insert(shoppingCart);

        }

    }
    /**
     * 查询购物车列表
     * @return
     */
    @Override
    public List<ShoppingCart> showShoppingCart() {
        return shoppingCartMapper.list(ShoppingCart
                                            .builder()
                                            .userId(BaseContext.getCurrentId())
                                            .build());
    }

    /**
     * 清空购物车
     */
    @Override
    public void cleanShoppingCart() {
        shoppingCartMapper.deleteByUserId(BaseContext.getCurrentId());
    }

    /**
     * 减少购物车中某件商品的数量（数量为 1 时直接移除）
     */
    @Override
    public void subShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart query = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, query);
        query.setUserId(BaseContext.getCurrentId());
        List<ShoppingCart> list = shoppingCartMapper.list(query);
        if (list == null || list.isEmpty()) {
            return;
        }
        ShoppingCart cart = list.get(0);
        if (cart.getNumber() != null && cart.getNumber() > 1) {
            cart.setNumber(cart.getNumber() - 1);
            shoppingCartMapper.updateById(cart);
        } else {
            shoppingCartMapper.deleteById(cart.getId(), BaseContext.getCurrentId());
        }
    }

    /**
     * 删除购物车中的某一条记录
     */
    @Override
    public void deleteById(Long id) {
        shoppingCartMapper.deleteById(id, BaseContext.getCurrentId());
    }
}
