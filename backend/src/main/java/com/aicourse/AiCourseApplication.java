package com.aicourse;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.aicourse.mapper")
public class AiCourseApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiCourseApplication.class, args);
    }
}
