package com.youmiao.controller.admin;


import com.youmiao.dto.DishDTO;
import com.youmiao.dto.DishPageQueryDTO;
import com.youmiao.entity.Dish;
import com.youmiao.result.PageResult;
import com.youmiao.result.Result;
import com.youmiao.service.DishService;
import com.youmiao.vo.DishVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;


/**
 * 商品管理
 */
@RestController
@RequestMapping("/admin/dish")
@Slf4j
@Tag(name = "商品管理")
public class DishController {
    @Autowired
    private DishService dishService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
         * 新增商品
         */
        @PostMapping
        @Operation(summary = "新增商品")
        public Result save(@RequestBody DishDTO dishDTO){
            log.info("新增商品：{}",dishDTO);
            dishService.saveWithFlavor(dishDTO);


            /**
                * 增删改操作需要先清理redis缓存
                * 调用清理缓存的方法，保证数据一致性：
             * */
            String key = "dish_" + dishDTO.getCategoryId();
            cleanCache(key);


            return Result.success();
        }

        /**
         * 商品分页查询

         */

        @GetMapping("/page")
        @Operation(summary = "商品分页查询")
        public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO){
            log.info("商品分页查询：{}",dishPageQueryDTO);
            PageResult pageResult = dishService.pageQuery(dishPageQueryDTO);
            return Result.success(pageResult);
        }


        /**
         * 批量删除商品
         */
        @DeleteMapping
        @Operation(summary = "批量删除商品")
        public  Result delete(@RequestParam List<Long> ids){
            log.info("批量删除商品：{}",ids);
            dishService.deleteBatch(ids);
            /**
                * 增删改操作需要先清理redis缓存
                * 调用清理缓存的方法，保证数据一致性：
             * */
            cleanCache("dish_*");
            return Result.success();
        }

        /**
         * 根据id查询商品
         */
        @GetMapping("/{id}")
        @Operation(summary = "根据id查询商品")
        public Result<DishVO> getById(@PathVariable Long id){
            log.info("根据id查询商品：{}",id);
            DishVO dishVO = dishService.getByIdWithFlavor(id);
            return Result.success(dishVO);
        }

    /**
     * 修改商品
     */
    @PutMapping
    @Operation(summary = "修改商品")
    public Result update(@RequestBody DishDTO dishDTO){
        log.info("修改商品：{}",dishDTO);
        dishService.updateWithFlavor(dishDTO);

        //清理缓存
        cleanCache("dish_*");

        return Result.success();
    }

    /**
     * 商品的起售、禁售
     * /admin/dish/status/{status}
     */
    @PostMapping("/status/{status}")
    @Operation(summary = "商品的起售、禁售")
    public Result startOrStop(@PathVariable Integer status, @RequestParam Long id){
        log.info("商品的起售、禁售：{}，{}",status,id);
        dishService.startOrStop(status,id);

        //将所有的商品缓存数据清理掉，所有以dish_开头的key
        cleanCache("dish_*");


        return Result.success();
    }

    /**
     * 根据分类id查询商品
     * 新增套餐时，右侧“添加商品”窗口按分类展示起售中的商品
     * /admin/dish/list?categoryId=xxx
     */
    @GetMapping("/list")
    @Operation(summary = "根据分类id查询商品")
    public Result<List<Dish>> list(Long categoryId){
        log.info("根据分类id查询商品：{}",categoryId);
        List<Dish> list = dishService.list(categoryId);
        return Result.success(list);
    }


    /**
     * 清理缓存
     * 采用暴力的方式，直接删除所有匹配的key
     * 后续使用spring cache进行缓存管理
     */
    public void cleanCache(String pattern){
        Set keys = redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }
}
