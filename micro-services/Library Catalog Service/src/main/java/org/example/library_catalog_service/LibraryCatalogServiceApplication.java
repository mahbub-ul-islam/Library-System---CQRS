package org.example.library_catalog_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        scanBasePackages = {
                "org.example.core_service",
                "org.example.library_catalog_service"
        }
)
public class LibraryCatalogServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryCatalogServiceApplication.class, args);
    }

}
