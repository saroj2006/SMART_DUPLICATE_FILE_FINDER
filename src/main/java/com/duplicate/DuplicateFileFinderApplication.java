package com.duplicate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DuplicateFileFinderApplication {
    public static void main(String[] args) {
        SpringApplication.run(DuplicateFileFinderApplication.class, args);
        System.out.println("Duplicate File Finder Web App Started!");
    }
}
