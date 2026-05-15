package com.secondhand.swap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SwapSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SwapSystemApplication.class, args);
    }
}
