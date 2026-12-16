package com.youmiao.service;


import com.youmiao.dto.DishDTO;
import com.youmiao.dto.DishPageQueryDTO;
import com.youmiao.entity.Dish;
import com.youmiao.result.PageResult;
import com.youmiao.vo.DishVO;

import java.util.List;

public interface DishService {
    /**
     * 新增商品
     * @param dishDTO
     */
    void saveWithFlavor(DishDTO dishDTO);

    /**
     * 商品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 根据id查询商品
     * @param ids
     * @return
     */
    void deleteBatch(List<Long> ids);
    /**
     * 根据id查询商品
     * @param id
     * @return
     */
    DishVO getByIdWithFlavor(Long id);

    /**
     * 根据id修改商品基本信息和对应的规格信息
     * @param dishDTO
     */
    void updateWithFlavor(DishDTO dishDTO);

    /**
     * 商品的起售、禁售
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);


    /**
     * 条件查询商品和规格
     * @param dish
     * @return
     */
    List<DishVO> listWithFlavor(Dish dish);

    /**
     * 根据分类id查询商品（查询起售中的商品，供新增套餐时选择商品用）
     * @param categoryId
     * @return
     */
    List<Dish> list(Long categoryId);
}
