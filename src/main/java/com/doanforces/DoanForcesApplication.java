package com.doanforces;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class DoanForcesApplication {

    public static void main(String[] args) {
        SpringApplication.run(DoanForcesApplication.class, args);
    }

}
