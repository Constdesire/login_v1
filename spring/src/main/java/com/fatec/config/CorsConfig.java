package com.fatec.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("*"); // Libera qualquer origem (incluindo o localhost:8081 do Expo)
        config.addAllowedHeader("*"); // Libera todos os headers (incluindo Authorization com o token)
        config.addAllowedMethod("*"); // Libera GET, POST, PUT, DELETE, OPTIONS, etc.
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}