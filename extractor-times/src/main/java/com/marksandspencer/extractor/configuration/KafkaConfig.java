package com.marksandspencer.extractor.configuration;


import com.marksandspencer.extractor.handler.LocationTimesUpdateHandler;
import com.marksandspencer.extractor.kafka.LocationTimesExtractor;
import com.marksandspencer.extractor.parser.I005MessageMarshaller;
import com.marksandspencer.extractor.parser.I005MessageParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

@Configuration
@EnableKafka
public class KafkaConfig {

    @Bean
    public LocationTimesExtractor listener(I005MessageMarshaller i005MessageMarshaller,
                                           I005MessageParser i005MessageParser,
                                           LocationTimesUpdateHandler locationTimesUpdateHandler) {
        return new LocationTimesExtractor(i005MessageMarshaller, i005MessageParser, locationTimesUpdateHandler);
    }
}
