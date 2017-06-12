package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.marksandspencer.dataextract.domain.Location;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.File;

import java.io.OutputStreamWriter;
import java.util.List;

public class ExtractUtility {

    public static String createJsonFile(final List<Location> locations) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        final String locationJson = mapper.writer().withDefaultPrettyPrinter().writeValueAsString(locations);

        final File tempFile = new File("products.json");

        final FileOutputStream tempFileOutputStream = new FileOutputStream(tempFile);
        final BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(tempFileOutputStream, 1024);
        final OutputStreamWriter writerOutputStream = new OutputStreamWriter(bufferedOutputStream, "UTF-8");


        final ObjectWriter objectWriter = mapper.writer();
        objectWriter.writeValue(writerOutputStream, locationJson);
        return tempFile.getName();

    }
}
