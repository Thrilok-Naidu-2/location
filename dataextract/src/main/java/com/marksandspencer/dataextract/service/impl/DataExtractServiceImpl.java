package com.marksandspencer.dataextract.service.impl;


import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.CsvExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.LocationRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Future;


/**
 * Created by b8569616_Sachin_Shetty on 20/04/2017.
 */

@Service
public class DataExtractServiceImpl implements DataExtractService {

    private LocationRepository locationRepository;

    private DataExtractStatusRepository dataExtractStatusRepository;

    private CloudBlobService cloudBlobService;

    @Value("${blob.extractInterval}")
    private int extractInterval;

    public DataExtractServiceImpl(final LocationRepository locationRepository, final DataExtractStatusRepository dataExtractStatusRepository,
                                  final CloudBlobService cloudBlobService) {
        this.locationRepository = locationRepository;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.cloudBlobService = cloudBlobService;
    }


    public List<Location> getLocationListing() {
        final List<Location> locationList = locationRepository.findAll();
        return locationList;
    }

    @Async
    public Future<String> extractData() {
        try {
            setExtractionStatus("started");
            final List<Location> location = getLocationListing();
//            String csvExtractName = csvExtractCreationService.createCsv(location);
            final String csvExtractName = CsvExtractUtility.createCsv(location);
            setExtractionStatus("completed");
            cloudBlobService.uploadDataExtract(csvExtractName);

        } catch (IOException e) {
            throw new NoExtractCreatedException(e.getMessage());
        }
        return new AsyncResult<>("");
    }


    public boolean isDataExtractionRunning() {
        final DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null && dataExtractStatus.getExtractStatus().equalsIgnoreCase("started")) {
            return true;
        } else {
            return false;
        }
    }

    private DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName("location");
    }


    private void setExtractionStatus(final String status) {
        if (status.equalsIgnoreCase("started")) {
            DataExtractStatus dataExtractStatus = getDataExtractStatus();
            if (dataExtractStatus != null) {
                dataExtractStatus.setExtractStatus(status);
                dataExtractStatus.setExtractTime(Instant.now());
                dataExtractStatusRepository.save(dataExtractStatus);
            } else {
                dataExtractStatus = new DataExtractStatus("location", Instant.now(), status);
                dataExtractStatusRepository.save(dataExtractStatus);
            }
        } else if (status.equalsIgnoreCase("completed")) {
            final DataExtractStatus extractStatus = getDataExtractStatus();
            extractStatus.setExtractStatus(status);
            extractStatus.setExtractTime(Instant.now());
            dataExtractStatusRepository.save(extractStatus);
        }
    }

    public boolean getLatestExtract() {
        boolean status = true;
        final DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null) {
            final Instant lastExtractDateTime = dataExtractStatus.getExtractTime();
            final Instant currentDate = Instant.now();

            if (ChronoUnit.HOURS.between(lastExtractDateTime, currentDate) < 8) {
                status = false;
            }
        }
        return status;
    }

}
