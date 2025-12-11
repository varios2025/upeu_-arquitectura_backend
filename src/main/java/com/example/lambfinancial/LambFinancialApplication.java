package com.example.lambfinancial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.FilterType;

@EnableAspectJAutoProxy
@SpringBootApplication
@ComponentScan(basePackages = "com.example.lambfinancial",
    excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.example.lambfinancial.interfaces.rest.*"))
public class LambFinancialApplication {

    public static void main(String[] args) {
        SpringApplication.run(LambFinancialApplication.class, args);
    }

}
