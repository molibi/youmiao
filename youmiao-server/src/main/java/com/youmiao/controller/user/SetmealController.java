package com.youmiao.controller.user;

import com.youmiao.constant.StatusConstant;
import com.youmiao.entity.Setmeal;
import com.youmiao.result.Result;
import com.youmiao.service.SetmealService;
import com.youmiao.vo.DishItemVO;
import com.youmiao.vo.SetmealVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userSetmealController")
@RequestMapping("/user/setmeal")
@Tag(name = "C端-护理套餐浏览接口")
public class SetmealController {
    @Autowired
    private SetmealService setmealService;

    /**
     * 查询起售中的护理套餐
     * categoryId 为空时返回全部起售套餐
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "根据分类id查询护理套餐（不传分类返回全部）")
    @Cacheable(value = "setmealCache", key = "#categoryId", condition = "#categoryId != null")
    public Result<List<Setmeal>> list(Long categoryId) {
        Setmeal setmeal = new Setmeal();
        setmeal.setCategoryId(categoryId);
        setmeal.setStatus(StatusConstant.ENABLE);

        List<Setmeal> list = setmealService.list(setmeal);
        return Result.success(list);
    }

    /**
     * 根据套餐id查询包含的护理项目列表
     *
     * @param id
     * @return
     */
    @GetMapping("/dish/{id}")
    @Operation(summary = "根据套餐id查询包含的护理项目列表")
    public Result<List<DishItemVO>> dishList(@PathVariable("id") Long id) {
        List<DishItemVO> list = setmealService.getDishItemById(id);
        return Result.success(list);
    }

    /**
     * 根据套餐id查询详情（含包含的护理项目）
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询护理套餐详情")
    public Result<SetmealVO> detail(@PathVariable Long id) {
        SetmealVO setmealVO = setmealService.getByIdWithDish(id);
        if (setmealVO == null || setmealVO.getId() == null) {
            return Result.error("护理套餐不存在或已下架");
        }
        return Result.success(setmealVO);
    }
}
