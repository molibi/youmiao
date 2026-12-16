package com.youmiao.mapper;

import com.youmiao.dto.UserPageQueryDTO;
import com.youmiao.entity.User;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    /**
     * 根据openid查询用户
     * @param openId
     * @return
     */
    @Select("select * from user where openid = #{openid}")
    User getByOpenId(String openId);

    /**
     * 根据手机号查询用户
     */
    @Select("select * from user where phone = #{phone}")
    User getByPhone(String phone);

    /**
     * 根据id查询用户
     */
    @Select("select * from user where id = #{id}")
    User getById(Long id);

    /**
     * 新增用户
     * @param user
     */
    void insert(User user);

    /**
     * 修改用户资料
     */
    void update(User user);

    /**
     * 管理端用户分页查询
     */
    Page<User> pageQuery(UserPageQueryDTO userPageQueryDTO);

    /**
     * 启用/禁用用户账号
     */
    @Update("update user set status = #{status} where id = #{id}")
    void updateStatus(@Param("status") Integer status, @Param("id") Long id);

    /**
     * 用户总数
     */
    @Select("select count(id) from user")
    Integer countAll();
}
