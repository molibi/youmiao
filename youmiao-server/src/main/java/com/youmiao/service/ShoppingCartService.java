package com.youmiao.service;

import com.youmiao.dto.ShoppingCartDTO;
import com.youmiao.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService {

    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 查询购物车列表
     * @return
     */
    List<ShoppingCart> showShoppingCart();

    /**
     * 清空购物车
     */
    void cleanShoppingCart();

    /**
     * 减少购物车中某件商品的数量（数量为 1 时直接移除）
     */
    void subShoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 删除购物车中的某一条记录
     */
    void deleteById(Long id);
}
