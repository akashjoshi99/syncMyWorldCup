package com.syncmyworldcup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SyncMyWorldCupApplication {

    public static void main(String[] args) {
        SpringApplication.run(SyncMyWorldCupApplication.class, args);
    }
}
