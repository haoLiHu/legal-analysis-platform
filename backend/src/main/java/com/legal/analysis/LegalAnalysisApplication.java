package com.legal.analysis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.legal.analysis.mapper")
public class LegalAnalysisApplication {

    public static void main(String[] args) {
        SpringApplication.run(LegalAnalysisApplication.class, args); 
        
    }

}