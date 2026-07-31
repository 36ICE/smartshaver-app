package org.lanjing.shaveriot.smartshaver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 智能剃须刀 IoT 设备管理小程序后端启动类。
 */
@SpringBootApplication
@MapperScan("org.lanjing.shaveriot.smartshaver.mapper")
@EnableScheduling
public class SmartShaverApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartShaverApplication.class, args);
    }

}
