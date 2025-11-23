package com.pg.leverx.RatingSystem.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

@Configuration
@EnableRetry
@ComponentScan(basePackages = "com.pg.leverx.RatingSystem")
public class AppConfig {
}
