package com.mcm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String samplesPath = Paths.get("samples").toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/samples/**")
                .addResourceLocations(samplesPath);
    }
}
