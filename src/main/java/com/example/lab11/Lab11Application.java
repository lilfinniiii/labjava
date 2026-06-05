package com.example.lab11;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
public class Lab11Application {

    @PostConstruct
    public void init() {
        // Примусово встановлюємо дефолтну таймзону для всього Java-додатка в UTC
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    public static void main(String[] args) {
        SpringApplication.run(Lab11Application.class, args);
    }
}