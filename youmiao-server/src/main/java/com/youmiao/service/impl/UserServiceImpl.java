package com.youmiao.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.youmiao.constant.MessageConstant;
import com.youmiao.dto.UserLoginDTO;
import com.youmiao.dto.UserPageQueryDTO;
import com.youmiao.entity.User;
import com.youmiao.exception.AccountLockedException;
import com.youmiao.exception.AccountNotFoundException;
import com.youmiao.exception.LoginFailedException;
import com.youmiao.mapper.UserMapper;
import com.youmiao.result.PageResult;
import com.youmiao.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    /**
     * 演示环境固定验证码
     */
    public static final String DEMO_CODE = "123456";

    @Autowired
    private UserMapper userMapper;

    /**
     * 手机号 + 验证码登录（自动注册）
     */
    @Override
    public User login(UserLoginDTO userLoginDTO) {
        String phone = userLoginDTO.getPhone();
        String code = userLoginDTO.getCode();
        if (!StringUtils.hasText(phone)) {
            throw new LoginFailedException("请输入手机号");
        }
        if (!phone.matches("^1\\d{10}$")) {
            throw new LoginFailedException("请输入正确的 11 位手机号");
        }
        if (!DEMO_CODE.equals(code)) {
            throw new LoginFailedException("验证码错误（演示环境请输入 123456）");
        }
        User user = userMapper.getByPhone(phone);
        if (user == null) {
            user = User.builder()
                    .name("喵友" + phone.substring(phone.length() - 4))
                    .phone(phone)
                    .sex("0")
                    .avatar("/images/login-cat.jpg")
                    .createTime(LocalDateTime.now())
                    .status(1)
                    .build();
            userMapper.insert(user);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new AccountLockedException("账号已被禁用，请联系门店客服");
        }
        return user;
    }

    @Override
    public User getById(Long id) {
        User user = userMapper.getById(id);
        if (user == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        return user;
    }

    @Override
    public void update(User user) {
        userMapper.update(user);
    }

    @Override
    public PageResult pageQuery(UserPageQueryDTO userPageQueryDTO) {
        int pageNum = userPageQueryDTO.getPage() > 0 ? userPageQueryDTO.getPage() : 1;
        int pageSize = userPageQueryDTO.getPageSize() > 0 ? userPageQueryDTO.getPageSize() : 10;
        PageHelper.startPage(pageNum, pageSize);
        Page<User> page = userMapper.pageQuery(userPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public void startOrStop(Integer status, Long id) {
        userMapper.updateStatus(status, id);
    }
}
