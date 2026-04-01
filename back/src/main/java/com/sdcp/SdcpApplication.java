package com.sdcp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 山东省一体化算力服务平台 - 启动类
 */
@SpringBootApplication
@MapperScan("com.sdcp.module.**.repository")
public class SdcpApplication {

    public static void main(String[] args) {
        SpringApplication.run(SdcpApplication.class, args);
    }

}
