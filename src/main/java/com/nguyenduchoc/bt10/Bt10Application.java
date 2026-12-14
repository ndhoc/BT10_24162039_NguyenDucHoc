package com.nguyenduchoc.bt10;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.nguyenduchoc.bt10.config", "com.nguyenduchoc.bt10.controller", "com.nguyenduchoc.bt10.data", "com.nguyenduchoc.bt10.mapper", "com.nguyenduchoc.bt10.security", "com.nguyenduchoc.bt10.service"})
@EntityScan("com.nguyenduchoc.bt10.entity")
@EnableJpaRepositories("com.nguyenduchoc.bt10.repository")
public class Bt10Application {
    public static void main(String[] args) {
        if (System.getProperty("spring.config.location") == null) {
            System.setProperty("spring.config.location", "classpath:/application.yml");
        }
        SpringApplication.run(Bt10Application.class, args);
    }
}
