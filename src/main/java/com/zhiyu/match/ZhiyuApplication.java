package com.zhiyu.match;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务开关在此统一开启：申请过期、订单超时关闭、通知清理、日志归档等。
 */
@EnableScheduling
@SpringBootApplication
@MapperScan("com.zhiyu.match.mapper")
public class ZhiyuApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhiyuApplication.class, args);
    }
}
