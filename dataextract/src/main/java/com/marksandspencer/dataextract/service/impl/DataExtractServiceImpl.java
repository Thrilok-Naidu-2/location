package com.marksandspencer.dataextract.service.impl;

import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.LocationRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Future;

/**
 * Created by b8569616_Sachin_Shetty on 20/04/2017.
 */

@Service
public class DataExtractServiceImpl implements DataExtractService {

    private LocationRepository locationRepository;
    private DataExtractStatusRepository dataExtractStatusRepository;

    public DataExtractServiceImpl(LocationRepository locationRepository,DataExtractStatusRepository dataExtractStatusRepository){
        this.locationRepository = locationRepository;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
    }


    public List<Location> getLocationListing() {
        List<Location> locationList = locationRepository.findAll();
        return locationList;
    }

    @Async
    public Future<String> extractData() throws NoExtractCreatedException {
        try {
            setExtractionStatus("started");
            List<Location> location = getLocationListing();
            createCsv(location);
            setExtractionStatus("completed");
        }
        catch(Exception e) {
            throw new NoExtractCreatedException(e.getMessage());
        }
        return new AsyncResult<String>("Data Extraction Complete");
    }

    private void createCsv(List<Location> location) throws IOException {
        CsvMapper mapper = new CsvMapper();
        CsvSchema schema = mapper.schemaFor(Location.class);
        schema = schema.withColumnSeparator(',');
        schema = schema.withHeader();

        ObjectWriter myObjectWriter = mapper.writer(schema);
        File tempFile = new File("locations.csv");

        FileOutputStream tempFileOutputStream = new FileOutputStream(tempFile);
        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(tempFileOutputStream, 1024);
        OutputStreamWriter writerOutputStream = new OutputStreamWriter(bufferedOutputStream, "UTF-8");
        myObjectWriter.writeValue(writerOutputStream, location);

    }

    @Override
    public boolean isDataExtractionRunning(){
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null && dataExtractStatus.getExtractStatus().equalsIgnoreCase("started")) {
            return true;
        }
        else {
            return false;
        }
    }

    private DataExtractStatus getDataExtractStatus(){
        return dataExtractStatusRepository.findByExtractName("location");
    }


    private void setExtractionStatus(String status){
        if (status.equalsIgnoreCase("started")) {
            DataExtractStatus dataExtractStatus = getDataExtractStatus();
            if (dataExtractStatus != null) {
                dataExtractStatus.setExtractStatus(status);
                dataExtractStatus.setExtractTime(new Date());
                dataExtractStatusRepository.save(dataExtractStatus);
            }
            else {
                dataExtractStatus = new DataExtractStatus("location", new Date(), status);
                dataExtractStatusRepository.save(dataExtractStatus);
            }
        }
        else if (status.equalsIgnoreCase("completed")) {
            DataExtractStatus extractStatus = dataExtractStatusRepository.findByExtractName("location");
            extractStatus.setExtractStatus(status);
            extractStatus.setExtractTime(new Date());
            dataExtractStatusRepository.save(extractStatus);
        }
    }


}
