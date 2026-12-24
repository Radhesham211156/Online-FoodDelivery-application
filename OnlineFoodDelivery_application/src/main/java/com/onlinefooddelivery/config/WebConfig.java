package com.onlinefooddelivery.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final ImageStorage storage;
    public WebConfig(ImageStorage storage) { this.storage = storage; }
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**").addResourceLocations(storage.dir().toUri().toString());
    }
}
