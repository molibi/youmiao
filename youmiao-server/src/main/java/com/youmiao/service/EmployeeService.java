package com.youmiao.service;

import com.youmiao.dto.EmployeeDTO;
import com.youmiao.dto.EmployeeLoginDTO;
import com.youmiao.dto.EmployeePageQueryDTO;
import com.youmiao.entity.Employee;
import com.youmiao.result.PageResult;

public interface EmployeeService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);

/**
 *新增员工
 * @param employeeDTO
 * @return
 */
    void save(EmployeeDTO employeeDTO);

    /**
     * 员工分页查询
     * @param employeePageQueryDTO
     * @return
     */
    PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO);
    /**
     * 启用禁用员工账号
     * @param status
     * @param id
     * @return
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据id查询员工
     * @param id
     * @return
     */
    Employee getById(Long id);

    /**
     * 编辑员工
     * @param employeeDTO
     * @return
     */
    void update(EmployeeDTO employeeDTO);
}
