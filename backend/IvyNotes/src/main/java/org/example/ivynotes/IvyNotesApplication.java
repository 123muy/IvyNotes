package org.example.ivynotes;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 春藤笔记 Spring Boot 启动类 */
@SpringBootApplication
@MapperScan("org.example.ivynotes.mapper")
public class IvyNotesApplication {
    public static void main(String[] args) {
        SpringApplication.run(IvyNotesApplication.class, args);
    }
}

