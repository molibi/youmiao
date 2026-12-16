package com.youmiao.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.youmiao.constant.MessageConstant;
import com.youmiao.constant.StatusConstant;
import com.youmiao.dto.DishDTO;
import com.youmiao.dto.DishPageQueryDTO;
import com.youmiao.entity.Dish;
import com.youmiao.entity.DishFlavor;
import com.youmiao.exception.BaseException;
import com.youmiao.exception.DeletionNotAllowedException;
import com.youmiao.mapper.DishFlavorMapper;
import com.youmiao.mapper.DishMapper;
import com.youmiao.mapper.SetmealDishMapper;
import com.youmiao.result.PageResult;
import com.youmiao.service.DishService;
import com.youmiao.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


@Service
@Slf4j
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;


    /**
     * 新增商品
     * @param dishDTO
     */
    @Override
    @Transactional
    public void saveWithFlavor(DishDTO dishDTO) {

        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        //向商品表插入数据
        dishMapper.insert(dish);

        //获取insert语句生成的主键
        Long dishId = dish.getId();

        List<DishFlavor> flavors = dishDTO.getFlavors();

        if (flavors != null && flavors.size() > 0){
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(dishId);
        }
            //向规格表插入n条数据
            dishFlavorMapper.insertBatch(flavors);
        }

    }
        /**
         * 商品分页查询
         * @param dishPageQueryDTO
         * @return
         */
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());

        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);

        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 批量删除商品
     * @param ids
     *
     * - 可以一次删除一个商品，也可以批量删除商品
     * - 起售中的商品不能删除
     * - 被套餐关联的商品不能删除
     * - 删除商品后，关联的规格数据也需要删除掉
     */
    @Override
    public void deleteBatch(List<Long> ids) {
        //判断当前商品是否能够删除---是否存在起售中的商品？？
        for (Long id : ids) {
            Dish dish = dishMapper.getById(id);
            if (dish.getStatus() == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        //判断当前商品是否能够删除---是否被套餐关联了？？
        List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(ids);
        if (setmealIds != null && setmealIds.size() > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        //删除商品表中的商品数据和商品关联的规格数据
        dishMapper.deleteBatchIds(ids);
        dishFlavorMapper.deleteBatchIds(ids);

    }

    /**
     * 根据id查询商品
     * @param id
     * @return
     */
    @Override
    public DishVO getByIdWithFlavor(Long id) {
        //根据id查询商品
        Dish dish = dishMapper.getById(id);
        //商品不存在时直接抛出业务异常，避免 BeanUtils 收到 null 抛 IllegalArgumentException
        if (dish == null) {
            throw new BaseException(MessageConstant.DISH_NOT_FOUND);
        }
        //根据商品id查询规格
        List<DishFlavor> flavors = dishFlavorMapper.getByDishId(id);

        //创建DishVO对象，将查询到的商品和规格数据复制到DishVO中
        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);
        dishVO.setFlavors(flavors);
        return dishVO;
    }

    /**
     * 根据id修改商品基本信息和对应的规格信息
     * @param dishDTO
     */
    @Override
    public void updateWithFlavor(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);

        //修改商品表基本信息
        dishMapper.update(dish);

        //删除原有的规格数据
        Long dishId = dishDTO.getId();
        dishFlavorMapper.deleteBatchIds(List.of(dishId));

        //添加新的规格数据
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0){
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(dishDTO.getId());
            }
            //向规格表插入n条数据
            dishFlavorMapper.insertBatch(flavors);
        }



    }
    /**
     * 起售/停用商品
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        Dish dish = new Dish();
        dish.setStatus(status);
        dish.setId(id);
        dishMapper.update(dish);
    }

    /**
     * 条件查询商品和规格
     * @param dish
     * @return
     */
    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据商品id查询对应的规格
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    /**
     * 根据分类id查询商品
     * @param categoryId
     * @return
     */
    @Override
    public List<Dish> list(Long categoryId) {
        Dish dish = Dish.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();
        return dishMapper.list(dish);
    }
}
