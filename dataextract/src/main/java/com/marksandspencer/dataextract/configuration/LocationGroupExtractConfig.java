package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.LocationGroup;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.LocationGroupMasterGroupingRepository;
import com.marksandspencer.dataextract.repository.LocationGroupRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;
import com.marksandspencer.dataextract.service.DataExtractorLocationGroupAsync;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.marksandspencer.dataextract.helper.ExtractTimeUtils.getExtractIntervalUnit;

@Configuration
public class LocationGroupExtractConfig {

    private static final String TEMP_JSON_FILE_NAME = "locationGroup.json";

    //This is a global name that needs to be unique across all services.
    public static final String EXTRACT_STATUS_RECORD_NAME = "locationGroup";

    @Bean
    public BlobContext locationGroupBlobContext(@Value("${storage.blob.resourceContext.locationGroupExtract.blobName}") final String blobName,
                                                @Value("${storage.blob.resourceContext.locationGroupExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                @Value("${storage.blob.resourceContext.locationGroupExtract.containerName}") final String containerName,
                                                @Value("${storage.blob.resourceContext.locationGroupExtract.extractInterval}") final int extractInterval,
                                                @Value("${storage.blob.resourceContext.locationGroupExtract.extractIntervalUnit}") final String extractIntervalUnit) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval), getExtractIntervalUnit(extractIntervalUnit));
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
        return extractInterval + 1;
    }

    @Bean
    public BlobManager locationGroupBlobManager(CloudBlobService cloudBlobService, BlobContext locationGroupBlobContext) {
        return new BlobManager(cloudBlobService, locationGroupBlobContext);
    }

    @Bean
    public ExtractUtility locationGroupExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
        return new ExtractUtility(tempDir, TEMP_JSON_FILE_NAME);
    }

    @Bean
    public ExtractTimeUtils locationGroupExtractTimeUtils(
            @Value("${storage.blob.resourceContext.locationGroupExtract.extractInterval}") int extractInterval,
            @Value("${storage.blob.resourceContext.locationGroupExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec,
            @Value("${storage.blob.resourceContext.locationGroupExtract.extractIntervalUnit}") final String extractIntervalUnit) {
        return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec, getExtractIntervalUnit(extractIntervalUnit));
    }

    @Bean
    public DataExtractStatusHelper locationGroupDataExtractStatusHelper(
            DataExtractStatusRepository dataExtractStatusRepository,
            ExtractTimeUtils locationGroupExtractTimeUtils) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, locationGroupExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public DataExtractorAsync<LocationGroup> locationGroupDataExtractorAsync(
            LocationGroupRepository groupRepository,
            LocationGroupMasterGroupingRepository locationGroupMasterGroupingRepository,
            BlobManager locationGroupBlobManager,
            ExtractUtility locationGroupExtractUtility,
            DataExtractStatusHelper locationGroupDataExtractStatusHelper) {
        return new DataExtractorLocationGroupAsync(groupRepository, locationGroupMasterGroupingRepository, locationGroupBlobManager, locationGroupExtractUtility, locationGroupDataExtractStatusHelper);
    }

    @Bean
    public DataExtractService locationGroupDataExtractService(
            DataExtractStatusHelper locationGroupDataExtractStatusHelper,
            DataExtractorAsync<LocationGroup> locationGroupDataExtractorAsync) {
        return new DataExtractServiceImpl<>(locationGroupDataExtractStatusHelper, locationGroupDataExtractorAsync);
    }

    @Bean
    public ResponseBuilder locationGroupResponseBuilder(ExtractTimeUtils locationGroupExtractTimeUtils, BlobManager locationGroupBlobManager) {
        return new ResponseBuilder(locationGroupExtractTimeUtils, locationGroupBlobManager);
    }

}
