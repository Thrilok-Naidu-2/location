package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.LocationRepository;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;


/**
 * Created by b8569616_Sachin_Shetty on 01/05/2017.
 */
public class DataExtractServiceImplTest {

    @Mock
    private LocationRepository mockLocationRepository;

    @Mock
    private DataExtractStatusRepository mockDataExtractRepository;

    @Mock
    private DataExtractStatus mockDataExtractStatus;


    @InjectMocks
    private DataExtractServiceImpl mockDataExtractService;

    private MockMvc mockMvc;

    @Mock
    private CsvExtractCreationService csvExtractCreationService;

    @Mock
    private CloudBlobService mockCloudBlobService;

    @Before
    public void setup(){
        MockitoAnnotations.initMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(mockDataExtractService).build();
    }

    @Test
    public void extractData() throws IOException {
        when(mockDataExtractRepository.findByExtractName("location")).thenReturn(mockDataExtractStatus);
        mockDataExtractService.extractData();
        verify(mockDataExtractStatus,times(1)).setExtractStatus("started");
        verify(csvExtractCreationService,times(1)).createCsv(anyList());
        verify(mockDataExtractStatus,times(1)).setExtractStatus("completed");
        verify(mockDataExtractRepository,times(2)).save(mockDataExtractStatus);
        verify(mockCloudBlobService,times(1)).uploadDataExtract();
    }
}
