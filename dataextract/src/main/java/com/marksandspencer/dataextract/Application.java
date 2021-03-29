package com.marksandspencer.dataextract;

/**
 * Created by b8569616_Sachin_Shetty on 20/04/2017.
 */
import com.marksandspencer.dataextract.exception.RequestHeaderMissingException;
import com.marksandspencer.dataextract.interceptor.LoggerInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.handler.MappedInterceptor;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories
@EnableAsync
@EnableWebMvc
public class Application {
    public static void main(final String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    @Autowired
    public MappedInterceptor getMappedInterceptor(LoggerInterceptor loggerInterceptor) {
        return new MappedInterceptor(new String[]{"/api/**/*"}, loggerInterceptor);
    }

    @ControllerAdvice
    public static class MyExceptionHandler {
        @ExceptionHandler(RequestHeaderMissingException.class)
        @ResponseBody
        public Map<String, Object> handler() {
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("status", "error");
            errorMap.put("message", "Sorry, your request is missing the 'Application-Name' header.");
            return errorMap;
        }
    }
}