package com.inventory.pos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class InventoryPosApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryPosApplication.class, args);
    }
}
