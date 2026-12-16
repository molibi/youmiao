package com.youmiao.service;

import com.youmiao.dto.UserLoginDTO;
import com.youmiao.dto.UserPageQueryDTO;
import com.youmiao.entity.User;
import com.youmiao.result.PageResult;

public interface UserService {

    /**
     * C端登录：手机号 + 验证码（演示环境验证码固定 123456），新手机号自动注册
     */
    User login(UserLoginDTO userLoginDTO);

    /**
     * 查询用户信息
     */
    User getById(Long id);

    /**
     * 修改用户资料
     */
    void update(User user);

    /**
     * 管理端-用户分页查询
     */
    PageResult pageQuery(UserPageQueryDTO userPageQueryDTO);

    /**
     * 管理端-启用/禁用用户
     */
    void startOrStop(Integer status, Long id);
}
