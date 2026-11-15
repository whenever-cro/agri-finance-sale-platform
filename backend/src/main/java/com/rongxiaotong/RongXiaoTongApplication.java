package com.rongxiaotong;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 融销通后端启动类。
 *
 * <p>对应《概要设计说明书》2.1 分层体系：Controller -> Service -> Mapper -> MySQL/Redis。</p>
 */
@SpringBootApplication
@EnableTransactionManagement
@MapperScan("com.rongxiaotong.mapper")
public class RongXiaoTongApplication {

    public static void main(String[] args) {
        SpringApplication.run(RongXiaoTongApplication.class, args);
    }
}
