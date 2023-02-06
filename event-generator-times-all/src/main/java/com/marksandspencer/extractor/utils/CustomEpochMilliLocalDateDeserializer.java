package com.marksandspencer.extractor.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class CustomEpochMilliLocalDateDeserializer extends JsonDeserializer<LocalDate> {

    public CustomEpochMilliLocalDateDeserializer() {
    }

    public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = (JsonNode)p.getCodec().readTree(p);
        String text = node.asText();
        return Instant.ofEpochMilli(Long.parseLong(text)).atZone(ZoneId.of("UTC")).toLocalDate();
    }
}
