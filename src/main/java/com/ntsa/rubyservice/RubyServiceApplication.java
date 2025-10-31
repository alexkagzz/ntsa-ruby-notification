package com.ntsa.rubyservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RubyServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RubyServiceApplication.class, args);
    }

}
