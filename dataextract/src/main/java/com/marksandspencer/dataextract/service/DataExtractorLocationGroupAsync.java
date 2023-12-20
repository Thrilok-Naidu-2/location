package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.LocationGroup;
import com.marksandspencer.dataextract.domain.LocationGroupInfo;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.LocationGroupMasterGroupingRepository;
import com.marksandspencer.dataextract.repository.LocationGroupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;

public class DataExtractorLocationGroupAsync extends DataExtractorAsync<LocationGroup> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final LocationGroupMasterGroupingRepository locationGroupMasterGroupingRepository;

    private static final String STATUS = "Setting extract status to {}";

    public DataExtractorLocationGroupAsync(
            final LocationGroupRepository locationGroupRepository,
            final LocationGroupMasterGroupingRepository locationGroupMasterGroupingRepository,
            final BlobManager blobManager,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper) {
        super(locationGroupRepository, blobManager, extractUtility, statusHelper);
        this.locationGroupMasterGroupingRepository = locationGroupMasterGroupingRepository;
    }

    @Async
    @Override
    public Future<String> startFullDataExtractAsync() {

        try {
            logger.debug("Getting documents for extract");
            final LocationGroupInfo locationGroupInfo = locationGroupMasterGroupingRepository.findGroupRelationShipsByParentGroupId();

            logger.debug("Creating JSON file for extract");
            final String jsonExtract = extractUtility.createJsonFile(locationGroupInfo);

            logger.debug("Uploading JSON file to blob store");
            blobManager.uploadFileAndWaitForCompletion(jsonExtract, WAITING_TIME_MS, SLEEPING_TIME_MS);

            logger.debug(STATUS, COMPLETED);
            statusHelper.setExtractionStatus(COMPLETED);
        } catch (InterruptedException interruptedException) {
            logger.debug(STATUS, FAILED);
            setExtractionStatusIgnoreError(FAILED);
            Thread.currentThread().interrupt();
            throw new NoExtractCreatedException("Extraction failed for `" + statusHelper.getExtractName() + "`" + interruptedException.getMessage());
        } catch (Exception exception) {
            logger.debug(STATUS, FAILED);
            setExtractionStatusIgnoreError(FAILED);
            throw new NoExtractCreatedException("Extraction failed for `" + statusHelper.getExtractName() + "`" + exception.getMessage());
        }
        return new AsyncResult<>("");
    }


}
