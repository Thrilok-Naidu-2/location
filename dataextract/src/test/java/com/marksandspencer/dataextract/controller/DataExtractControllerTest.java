package com.marksandspencer.dataextract.controller;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.marksandspencer.dataextract.config.Constant;
import com.marksandspencer.dataextract.service.CloudBlobService;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.*;


/**
 * Created by b8569616_Sachin_Shetty on 01/05/2017.
 */
public class DataExtractControllerTest {

    private static final String LOCATION_PATH = "/api/v1/extractdata";

    private MockMvc mockMvc;

    @InjectMocks
    private DataExtractController mockDataExtractController;

    @Mock
    private DataExtractService mockDataExtractService;

    @Mock
    private CloudBlobService mockCloudBlobService;

    @Before
    public void setup(){
        MockitoAnnotations.initMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(mockDataExtractController).build();
    }


    @Test
    public void whenNoExtractIsRunning() throws Exception {
        String result = Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.getLatestExtract()).thenReturn(true);
        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get(LOCATION_PATH)).andReturn();
        Assert.assertEquals(mvcResult.getResponse().getContentAsString(),result);
    }

    @Test
    public void whenExtractIsRunning() throws Exception {
        String result = Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE;
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(true);
        when(mockDataExtractService.getLatestExtract()).thenReturn(true);
        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get(LOCATION_PATH)).andReturn();
        Assert.assertEquals(mvcResult.getResponse().getContentAsString(),result);
    }

    @Test
    public void whenSharedAccessSignatureisCreated() throws Exception {
        String sharedAccessSignature = "https://devdataextractblob.blob.core.windows.net/dataextractcontainer/locations.csv?sig=4WJ%2BuffOIjscM1m9bGY0WRIT7tUr5bXqcFbsKY443qs%3D&sv=2016-05-31&si=locationExtractSasPolicy&sr=b";
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.getLatestExtract()).thenReturn(false);
        when(mockCloudBlobService.getSharedAccessSignatureUriWithPolicy()).thenReturn(sharedAccessSignature);

        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get(LOCATION_PATH)).andReturn();
        Assert.assertEquals(mvcResult.getResponse().getContentAsString(),sharedAccessSignature);
        verify(mockCloudBlobService,times(1)).getSharedAccessSignatureUriWithPolicy();
    }

    @Test
    public void whenDataIsExtracted() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.getLatestExtract()).thenReturn(true);
        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get(LOCATION_PATH)).andReturn();
        verify(mockDataExtractService,times(1)).extractData();
    }
}
