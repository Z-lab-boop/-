package com.neusoft.nep;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.neusoft.nep.**.mapper")
@SpringBootApplication
public class NepBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(NepBackendApplication.class, args);
    }
}
