package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.marksandspencer.dataextract.domain.Location;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.File;

import java.io.OutputStreamWriter;
import java.util.List;

/**
 * Created by b8569616_Sachin_Shetty on 07/05/2017.
 */
public class CsvExtractUtility {

    public static String createCsv(final List<Location> location) throws IOException {
        final CsvMapper csvMapper = new CsvMapper();
        CsvSchema schema = csvMapper.schemaFor(Location.class);
        schema = schema.withColumnSeparator(',');
        schema = schema.withHeader();

        final ObjectWriter myObjectWriter = csvMapper.writer(schema);
        final File tempFile = new File("locations.csv");

        final FileOutputStream tempFileOutputStream = new FileOutputStream(tempFile);
        final BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(tempFileOutputStream, 1024);
        final OutputStreamWriter writerOutputStream = new OutputStreamWriter(bufferedOutputStream, "UTF-8");
        myObjectWriter.writeValue(writerOutputStream, location);
        return tempFile.getName();
    }
}
