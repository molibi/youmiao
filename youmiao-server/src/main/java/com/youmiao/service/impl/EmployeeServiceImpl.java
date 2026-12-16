package com.youmiao.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.youmiao.constant.MessageConstant;
import com.youmiao.constant.PasswordConstant;
import com.youmiao.constant.StatusConstant;
import com.youmiao.dto.EmployeeDTO;
import com.youmiao.dto.EmployeeLoginDTO;
import com.youmiao.dto.EmployeePageQueryDTO;
import com.youmiao.entity.Employee;
import com.youmiao.exception.AccountLockedException;
import com.youmiao.exception.AccountNotFoundException;
import com.youmiao.exception.PasswordErrorException;
import com.youmiao.mapper.EmployeeMapper;
import com.youmiao.result.PageResult;
import com.youmiao.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        // 完善了登录部分的密码加密

        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    /**
    *新增员工
    * @param employeeDTO
    * @return
    */
    @Override
    public void save(EmployeeDTO employeeDTO) {

        System.out.println("当前线程id"+Thread.currentThread().getId());
        //
        Employee employee = new Employee();
        // 对象属性拷贝
        BeanUtils.copyProperties(employeeDTO, employee);
        //补全employee属性
        //用户名有唯一约束
        //默认密码
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));
        //状态默认启用（1），新增后可直接登录后台
        employee.setStatus(StatusConstant.ENABLE);
        //创建时间修改时间
     //   employee.setCreateTime(LocalDateTime.now());
     //   employee.setUpdateTime(LocalDateTime.now());

        //记录当前创建人和修改人id
        // 使用ThreadLocal获取当前线程的id
        //已经将ThreadLocal封装到BaseContext中
      //  employee.setCreateUser(BaseContext.getCurrentId());
      //  employee.setUpdateUser(BaseContext.getCurrentId());

        employeeMapper.insert(employee);

    }

    /**
     * 员工分页查询
     * @param employeePageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        //select * from employee limit 0,10
        //使用PageHelper插件进行分页查询
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());

        Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);

        long total = page.getTotal();
        List<Employee> records = page.getResult();
        return new PageResult(total, records);
    }

    /**
     * 启用禁用员工
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        //update employee set status = ? where id = ?

        Employee employee = Employee.builder()
                .status(status)
                .id(id)
                .build();

        employeeMapper.update(employee);
    }
    /**
     * 根据id查询员工
     * @param id
     * @return
     */
    @Override
    public Employee getById(Long id) {
        Employee employee = employeeMapper.selectById(id);
        employee.setPassword("****");
        return employee;
    }

    /**
     * 编辑员工
     * @param employeeDTO
     * @return
     */
    @Override
    public void update(EmployeeDTO employeeDTO) {
        //方案一
/*        Employee employee = Employee.builder()
                .id(employeeDTO.getId())
                .username(employeeDTO.getUsername())
                .name(employeeDTO.getName())
                .phone(employeeDTO.getPhone())
                .sex(employeeDTO.getSex())
                .idNumber(employeeDTO.getIdNumber())
                .updateTime(LocalDateTime.now())
                .updateUser(BaseContext.getCurrentId())
                .build();*/
        //方案二
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        //补齐更新时间更新人
   //     employee.setUpdateTime(LocalDateTime.now());
   //     employee.setUpdateUser(BaseContext.getCurrentId());

        employeeMapper.update(employee);
    }

}
