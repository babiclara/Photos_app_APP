package org.example.photos_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PhotosAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(PhotosAppApplication.class, args);
    }

}
