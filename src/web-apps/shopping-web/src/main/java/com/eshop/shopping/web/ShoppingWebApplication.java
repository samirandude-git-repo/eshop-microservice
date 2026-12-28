package com.eshop.shopping.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ShoppingWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShoppingWebApplication.class, args);
    }
}
