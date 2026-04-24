package com.ant.context;

/**
 * <p>
 * 基于ThreadLocal封装工具类，用于保存和获取当前登录用户id
 * </p>
 *
 * @author ant
 * @since 2023-01-06
 */
public class BaseContext {

    public static ThreadLocal<Long> threadLocal = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        threadLocal.set(id);
    }

    public static Long getCurrentId() {
        return threadLocal.get();
    }

    public static void removeCurrentId() {
        threadLocal.remove();
    }

}
