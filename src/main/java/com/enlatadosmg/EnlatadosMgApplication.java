package com.enlatadosmg;

import com.vaadin.flow.spring.annotation.EnableVaadin;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
@EnableVaadin("com.enlatadosmg.view")
public class EnlatadosMgApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnlatadosMgApplication.class, args);
    }
}
