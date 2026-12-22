package com.chance.picturebackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy(exposeProxy = true)
public class ChancePictureBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChancePictureBackendApplication.class, args);
    }

}
