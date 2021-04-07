package com.marksandspencer.location.configuration;

import com.marksandspencer.location.interceptor.LoggerInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration("WebConfig")
public class WebConfig implements WebMvcConfigurer {

    public static final String ALLOWED_ORIGINS = "*"; // @TODO Move this to config file later

    private static final String SWAGGER_HOME_PAGE = "/swagger-ui/index.html";

    @Override
    public void addCorsMappings(final CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(ALLOWED_ORIGINS)
                .allowedMethods("HEAD", "GET", "POST");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoggerInterceptor())
                .addPathPatterns("/api/locations/**");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", SWAGGER_HOME_PAGE);
        registry.addRedirectViewController("/swagger-ui.html", SWAGGER_HOME_PAGE);
    }
}
