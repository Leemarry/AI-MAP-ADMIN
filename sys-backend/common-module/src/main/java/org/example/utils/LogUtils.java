package org.example.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 日志工具类
 * 提供统一的日志记录方法，方便在控制台打印日志
 */
public class LogUtils {
    
    /**
     * 获取Logger实例
     * @param clazz 类对象
     * @return Logger实例
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }
    
    /**
     * 记录DEBUG级别日志
     * @param clazz 类对象
     * @param message 日志信息
     */
    public static void debug(Class<?> clazz, String message) {
        getLogger(clazz).debug(message);
    }
    
    /**
     * 记录DEBUG级别日志
     * @param clazz 类对象
     * @param message 日志信息
     * @param throwable 异常对象
     */
    public static void debug(Class<?> clazz, String message, Throwable throwable) {
        getLogger(clazz).debug(message, throwable);
    }
    
    /**
     * 记录INFO级别日志
     * @param clazz 类对象
     * @param message 日志信息
     */
    public static void info(Class<?> clazz, String message) {
        getLogger(clazz).info(message);
    }
    
    /**
     * 记录INFO级别日志
     * @param clazz 类对象
     * @param message 日志信息
     * @param throwable 异常对象
     */
    public static void info(Class<?> clazz, String message, Throwable throwable) {
        getLogger(clazz).info(message, throwable);
    }
    
    /**
     * 记录WARN级别日志
     * @param clazz 类对象
     * @param message 日志信息
     */
    public static void warn(Class<?> clazz, String message) {
        getLogger(clazz).warn(message);
    }
    
    /**
     * 记录WARN级别日志
     * @param clazz 类对象
     * @param message 日志信息
     * @param throwable 异常对象
     */
    public static void warn(Class<?> clazz, String message, Throwable throwable) {
        getLogger(clazz).warn(message, throwable);
    }
    
    /**
     * 记录ERROR级别日志
     * @param clazz 类对象
     * @param message 日志信息
     */
    public static void error(Class<?> clazz, String message) {
        getLogger(clazz).error(message);
    }
    
    /**
     * 记录ERROR级别日志
     * @param clazz 类对象
     * @param message 日志信息
     * @param throwable 异常对象
     */
    public static void error(Class<?> clazz, String message, Throwable throwable) {
        getLogger(clazz).error(message, throwable);
    }
}