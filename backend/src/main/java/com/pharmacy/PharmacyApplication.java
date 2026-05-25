package com.pharmacy;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.context.annotation.Bean;
@SpringBootApplication
public class PharmacyApplication {
    public static void main(String[] args) { SpringApplication.run(PharmacyApplication.class, args); }
    @Bean
    public WebMvcConfigurer cors() {
        return new WebMvcConfigurer() {
            @Override public void addCorsMappings(CorsRegistry r) {
                r.addMapping("/api/**").allowedOrigins("http://localhost:8081").allowedMethods("*");
            }
        };
    }
}
