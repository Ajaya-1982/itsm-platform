package com.itsm.filerepo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FileRepositoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileRepositoryServiceApplication.class, args);
    }
}
