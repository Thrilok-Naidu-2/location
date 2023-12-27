package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.location.times.LocationTimes;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.LocationTimesRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.marksandspencer.dataextract.helper.ExtractTimeUtils.getExtractIntervalUnit;

@Configuration
public class LocationTimesExtractConfig {

    private static final String TEMP_JSON_FILE_NAME = "locationTimes.json";

    //This is a global name that needs to be unique across all services.
    public static final String EXTRACT_STATUS_RECORD_NAME = "locationTimes";

    @Bean
    public BlobContext locationTimesBlobContext(@Value("${storage.blob.resourceContext.locationTimesExtract.blobName}") final String blobName,
                                                @Value("${storage.blob.resourceContext.locationTimesExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                @Value("${storage.blob.resourceContext.locationTimesExtract.containerName}") final String containerName,
                                                @Value("${storage.blob.resourceContext.locationTimesExtract.extractInterval}") final int extractInterval,
                                                @Value("${storage.blob.resourceContext.locationTimesExtract.extractIntervalUnit}") final String extractIntervalUnit) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval), getExtractIntervalUnit(extractIntervalUnit));
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
        return extractInterval + 1;
    }

    @Bean
    public BlobManager locationTimesBlobManager(CloudBlobService cloudBlobService, BlobContext locationTimesBlobContext) {
        return new BlobManager(cloudBlobService, locationTimesBlobContext);
    }

    @Bean
    public ExtractUtility locationTimesExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
        return new ExtractUtility(tempDir, TEMP_JSON_FILE_NAME);
    }

    @Bean
    public ExtractTimeUtils locationTimesExtractTimeUtils(
            @Value("${storage.blob.resourceContext.locationTimesExtract.extractInterval}") int extractInterval,
            @Value("${storage.blob.resourceContext.locationTimesExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec,
            @Value("${storage.blob.resourceContext.locationGroupExtract.extractIntervalUnit}") final String extractIntervalUnit) {
        return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec, getExtractIntervalUnit(extractIntervalUnit));
    }

    @Bean
    public DataExtractStatusHelper locationTimesDataExtractStatusHelper(
            DataExtractStatusRepository dataExtractStatusRepository,
            ExtractTimeUtils locationTimesExtractTimeUtils) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, locationTimesExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public DataExtractorAsync<LocationTimes> locationTimesDataExtractorAsync(
            LocationTimesRepository repository,
            BlobManager locationTimesBlobManager,
            ExtractUtility locationTimesExtractUtility,
            DataExtractStatusHelper locationTimesDataExtractStatusHelper) {
        return new DataExtractorAsync<>(repository, locationTimesBlobManager, locationTimesExtractUtility, locationTimesDataExtractStatusHelper);
    }

    @Bean
    public DataExtractService locationTimesDataExtractService(
            DataExtractStatusHelper locationTimesDataExtractStatusHelper,
            DataExtractorAsync<LocationTimes> locationTimesDataExtractorAsync) {
        return new DataExtractServiceImpl<>(locationTimesDataExtractStatusHelper, locationTimesDataExtractorAsync);
    }

    @Bean
    public ResponseBuilder locationTimesResponseBuilder(ExtractTimeUtils locationTimesExtractTimeUtils, BlobManager locationTimesBlobManager) {
        return new ResponseBuilder(locationTimesExtractTimeUtils, locationTimesBlobManager);
    }

}
