package com.tokendiet.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Central configuration. Property bindings live in {@link AppProperties}.
 */
@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class AppConfig {
}
