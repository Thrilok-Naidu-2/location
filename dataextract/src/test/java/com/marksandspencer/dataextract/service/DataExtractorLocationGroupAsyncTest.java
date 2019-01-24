package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.exception.ExtractUploadConfirmationException;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.LocationGroupInfo;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.LocationGroupMasterGroupingRepository;
import com.marksandspencer.dataextract.testdata.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DataExtractorLocationGroupAsyncTest {

    private static final String JSON_FILE_PATH = "jsonFilePath";

    @Mock
    private LocationGroupMasterGroupingRepository locationGroupMasterGroupingRepository;

    @Mock
    private BlobManager blobManager;

    @Mock
    private ExtractUtility extractUtility;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @InjectMocks
    private DataExtractorLocationGroupAsync asyncExtractor;


    private static final int WAITING_TIME_MS = 300000; //5 MIN

    private static final int SLEEPING_TIME_MS = 5000; // 5 Seconds

    @Test
    public void startDataExtract() throws IOException, InterruptedException {
        LocationGroupInfo locationGroupInfo = TestDataFactory.getLocationGroupInfo();

        when(locationGroupMasterGroupingRepository.findGroupRelationShipsByParentGroupId()).thenReturn(locationGroupInfo);
        when(extractUtility.createJsonFile(locationGroupInfo)).thenReturn(JSON_FILE_PATH);

        asyncExtractor.startFullDataExtractAsync();

        InOrder inOrder = inOrder(blobManager, statusHelper);

        inOrder.verify(blobManager, times(1)).uploadFileAndWaitForCompletion(JSON_FILE_PATH , WAITING_TIME_MS, SLEEPING_TIME_MS);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingData() throws IOException, InterruptedException {
        when(locationGroupMasterGroupingRepository.findGroupRelationShipsByParentGroupId()).thenThrow(new IllegalArgumentException("Test exception"));

        try {
            asyncExtractor.startFullDataExtractAsync();
            fail("Should receive exception.");
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(blobManager, never()).uploadFileAndWaitForCompletion(anyString() , anyInt() , anyInt());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }

    @Test
    @DisplayName("Fail extraction if Blob Manger throws ExtractUploadConfirmationException")
    public void shouldSetStatusFailedIfThereIsExceptionFromBlobManager() throws IOException, InterruptedException {
        Mockito.doThrow(new ExtractUploadConfirmationException("a message")).when(blobManager).uploadFileAndWaitForCompletion(null , WAITING_TIME_MS , SLEEPING_TIME_MS);
        Executable fullExtractorTestExecutable = () -> asyncExtractor.startFullDataExtractAsync();
        assertThrows(NoExtractCreatedException.class, fullExtractorTestExecutable, "a message");
        verify(blobManager, never()).uploadFileAndWaitForCompletion(anyString() , anyInt() , anyInt());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }

}