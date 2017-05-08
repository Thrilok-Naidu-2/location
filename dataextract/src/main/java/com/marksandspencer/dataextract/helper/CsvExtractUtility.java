package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.marksandspencer.dataextract.domain.Location;

import java.io.*;
import java.util.List;

/**
 * Created by b8569616_Sachin_Shetty on 07/05/2017.
 */
public class CsvExtractUtility {

    public static String createCsv(List<Location> location) throws IOException {
        CsvMapper csvMapper = new CsvMapper();
        CsvSchema schema = csvMapper.schemaFor(Location.class);
        schema = schema.withColumnSeparator(',');
        schema = schema.withHeader();

        ObjectWriter myObjectWriter = csvMapper.writer(schema);
        File tempFile = new File("locations.csv");

        FileOutputStream tempFileOutputStream = new FileOutputStream(tempFile);
        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(tempFileOutputStream, 1024);
        OutputStreamWriter writerOutputStream = new OutputStreamWriter(bufferedOutputStream, "UTF-8");
        myObjectWriter.writeValue(writerOutputStream, location);
        return tempFile.getName();
    }
}
