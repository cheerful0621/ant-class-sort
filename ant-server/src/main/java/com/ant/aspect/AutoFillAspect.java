package com.ant.aspect;

import com.ant.annotation.AutoFill;
import com.ant.constant.AutoFillConstant;
import com.ant.context.BaseContext;
import com.ant.enumeration.OperationType;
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
 * 自定义切面，实现公共字段自动填充功能
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {
    /**
     * 拦截的切入点
     */
    @Pointcut("execution(* com.ant.mapper.*.*(..)) && @annotation(com.ant.annotation.AutoFill)")
    public void autoFillPointCut(){}


    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint){
        log.info("开始进行公共字段填充");

        //获取当前方法类型
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = methodSignature.getMethod().getAnnotation(AutoFill.class);
        log.info("autoFill = {}", autoFill);
        OperationType operationType = autoFill.value();


        //获取参数
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0){
            return;
        }
        Object object = args[0];
        //为公共字段赋值
        LocalDateTime now = LocalDateTime.now();
        long id = BaseContext.getCurrentId();

        if(operationType == OperationType.INSERT){
            //为4个字段赋值
            try {
                Method setCreateTime = object.getClass().getMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setUpdateTime = object.getClass().getMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setCreateUser = object.getClass().getMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method setUpdateUser = object.getClass().getMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                setCreateTime.invoke(object, now);
                setUpdateTime.invoke(object, now);
                setCreateUser.invoke(object, id);
                setUpdateUser.invoke(object, id);
            } catch (Exception e) {
                log.error("公共字段填充出现异常 {}",e,e);
                throw new RuntimeException(e);
            }

        }else if(operationType == OperationType.UPDATE){
            try {
                Method setUpdateTime = object.getClass().getMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = object.getClass().getMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                setUpdateTime.invoke(object, now);
                setUpdateUser.invoke(object, id);
            } catch (Exception e) {
                log.error("公共字段填充出现异常 {}",e,e);
                throw new RuntimeException(e);
            }
        }
    }
}
