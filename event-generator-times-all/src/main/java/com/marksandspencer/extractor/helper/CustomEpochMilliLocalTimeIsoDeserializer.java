package com.marksandspencer.extractor.helper;


import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

public class CustomEpochMilliLocalTimeIsoDeserializer extends JsonDeserializer<LocalTime> {

    public LocalTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = (JsonNode) p.getCodec().readTree(p);
        String text = node.asText();
        System.out.println("here");
        return Instant.ofEpochMilli(Long.valueOf(text)).atZone(ZoneId.of("UTC")).toLocalTime();
    }
}
