package com.youmiao.aspect;

import com.youmiao.annotation.AutoFill;
import com.youmiao.constant.AutoFillConstant;
import com.youmiao.context.BaseContext;
import com.youmiao.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 自定义切面，实现公共字段自动填充处理逻辑
 */
@Slf4j
@Aspect  // 表示当前类是一个切面类
@Component
public class AutoFillAspect {

    /**
     * 切入点
     */
    @Pointcut("execution(* com.youmiao.mapper.*.*(..)) && @annotation(com.youmiao.annotation.AutoFill)")
    // 表示当前切入点匹配com.youmiao.mapper包下的所有方法 并且这些方法上需要有AutoFill注解
    public void autoFillPointCut() {
    }

    /**
     * 前置通知
     */
    @Before("autoFillPointCut()")
    // 表示在切入点方法执行之前执行
    public void autoFill(JoinPoint joinPoint) {
        //JoinPoint 表示连接点，即被拦截的方法
        log.info("JoinPoint: {}", joinPoint);


        //获取到当前被拦截的方法上的数据库操作类型
        //1、获取方法签名对象
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        //2、获取方法上的AutoFill注解
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        //获取注解中的数据库操作类型
        OperationType operationType = autoFill.value();

        //获取当前被拦截的方法参数---实体对象
        //约定了方法参数中，实体对象是第一个参数
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return;
        }
        //获取实体对象
        Object entity = args[0];

        //准备需要填充的数据
        LocalDateTime now = LocalDateTime.now();  // 当前时间
        Long currentId = BaseContext.getCurrentId();  // 当前用户ID
        log.info("currentId: {} now: {}", currentId, now);

        //=根据当前不同的操作类型，为对应的属性通过反射来赋值
        if (operationType == OperationType.INSERT) {
            //为4个公共字段赋值
            try {
                Method setCreateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setCreateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);


                //通过反射为对象属性赋值   invoke()方法:entity对象, now:当前时间
                setCreateTime.invoke(entity, now);
                setCreateUser.invoke(entity, currentId);
                setUpdateTime.invoke(entity, now);
                setUpdateUser.invoke(entity, currentId);
            } catch (Exception e) {
                e.printStackTrace();
            }


        }
        if (operationType == OperationType.UPDATE) {
            //为4个公共字段赋值
            try {
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                //通过反射为对象属性赋值   invoke()方法:entity对象, now:当前时间
                setUpdateTime.invoke(entity, now);
                setUpdateUser.invoke(entity, currentId);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
