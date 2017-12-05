package com.marksandspencer.helper.datetime;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.time.LocalTime;

//TODO should be moved to common utils
/**
 * This custom serializer provides the ISO-8601 format of a LocalTime.
 * Custom serializer is used because while Jackson can serialize LocalTime but the format is not ISO-8601 format.
 * Also could not achieve the required result with the @JsonFormat annotation.
 */
public class CustomLocalTimeIsoSerializer extends JsonSerializer<LocalTime> {

    @Override
    public void serialize(final LocalTime value, JsonGenerator gen, final SerializerProvider serializers) throws IOException {
        //LocalTime.toString() provides the ISO-8601 format by contract
        gen.writeString(value.toString());
    }
}
