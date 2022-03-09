package com.marksandspencer.extractor.configuration;


import com.marksandspencer.extractor.kafka.LocationExtractor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

@Configuration
@EnableKafka
public class KafkaConfig {

    @Bean
    public LocationExtractor listener() {
        return new LocationExtractor();
    }


}
