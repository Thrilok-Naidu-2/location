package com.marksandspencer.helper.datetime;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.time.LocalTime;

//TODO should be moved to common utils
/**
 * This custom deserializer provides LocalTime from an ISO-8601 time string.
 * Custom deserializer is used because the default Jackson LocalTime deserializer expects different format
 * and could not achieve the required result with the @JsonFormat annotation either.
 */
public class CustomLocalTimeIsoDeserializer extends JsonDeserializer<LocalTime> {

    @Override
    public LocalTime deserialize(final JsonParser p, final DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);
        String text = node.asText();
        return LocalTime.parse(text);
    }
}
