package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.helper.CsvExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.LocationRepository;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.anyString;


/**
 * Created by b8569616_Sachin_Shetty on 01/05/2017.
 */
public class DataExtractServiceImplTest {

    @Mock
    private DataExtractStatusRepository mockDataExtractRepository;

    @Mock
    private DataExtractStatus mockDataExtractStatus;


    @InjectMocks
    private DataExtractServiceImpl dataExtractService;

    @Mock
    private LocationRepository mockLocationRepository;


    @Mock
    private CsvExtractUtility mockCsvExtractCreationService;

    @Mock
    private CloudBlobService mockCloudBlobService;

    private List<Location> locationList = new ArrayList<>();

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void extractData() throws IOException {
        when(mockDataExtractRepository.findByExtractName(Constant.EXTRACT_NAME)).thenReturn(mockDataExtractStatus);
        when(mockLocationRepository.findAll()).thenReturn(locationList);
        dataExtractService.extractData();
        verify(mockDataExtractStatus, times(1)).setExtractStatus(Constant.STARTED);
        verify(mockDataExtractStatus, times(1)).setExtractStatus(Constant.COMPLETED);
        verify(mockDataExtractRepository, times(2)).save(mockDataExtractStatus);
        verify(mockCloudBlobService, times(1)).uploadDataExtract(anyString());
    }

    @Test
    public void isExtractLatest() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(Constant.EXTRACT_NAME, Instant.now().minus(9, ChronoUnit.HOURS), Constant.COMPLETED);
        when(mockDataExtractRepository.findByExtractName("location")).thenReturn(dataExtractStatus);
        final boolean flag = dataExtractService.getLatestExtract();
        Assert.assertTrue("Extract has expired", flag);
    }

    @Test
    public void isExtractExpired() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(Constant.EXTRACT_NAME, Instant.now().minus(7, ChronoUnit.HOURS), Constant.COMPLETED);
        when(mockDataExtractRepository.findByExtractName("location")).thenReturn(dataExtractStatus);
        final boolean flag = dataExtractService.getLatestExtract();
        Assert.assertFalse(flag);
    }
}
