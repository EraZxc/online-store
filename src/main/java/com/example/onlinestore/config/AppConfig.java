package com.example.onlinestore.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class AppConfig {
    @Bean
    public String applicationName(){
        System.out.println("Creating applicationName Bean!");
        return "OnlineStore";
    }

}
