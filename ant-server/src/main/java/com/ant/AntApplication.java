package com.ant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement//开启注解方式的事务管理
@Slf4j
@EnableCaching//开启缓存功能
public class AntApplication {

    public static void main(String[] args) {
        SpringApplication.run(AntApplication.class, args);
        log.info("蚁睿课排服务器启动");
    }

}
