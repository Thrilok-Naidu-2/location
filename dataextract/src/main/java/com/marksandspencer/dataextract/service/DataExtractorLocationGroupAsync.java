package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.exception.ExtractUploadConfirmationException;
import com.marksandspencer.blob.service.BlobManager;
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

public class DataExtractorLocationGroupAsync extends DataExtractorAsync {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final LocationGroupMasterGroupingRepository locationGroupMasterGroupingRepository;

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
    public Future<String> startFullDataExtractAsync() {

        try {
            logger.debug("Getting documents for extract");
            final LocationGroupInfo locationGroupInfo = locationGroupMasterGroupingRepository.findGroupRelationShipsByParentGroupId();

            logger.debug("Creating JSON file for extract");
            final String jsonExtract = extractUtility.createJsonFile(locationGroupInfo);
            try {
                logger.debug("Uploading JSON file to blob store");
                blobManager.uploadFileAndWaitForCompletion(jsonExtract, WAITING_TIME_MS, SLEEPING_TIME_MS);
            } catch (ExtractUploadConfirmationException exception) {
                logger.error(exception.getMessage(), exception);
            }

            logger.debug("Setting extract status to " + COMPLETED);
            statusHelper.setExtractionStatus(COMPLETED);
        } catch (Throwable throwable) {
            logger.error("Extraction failed for `" + statusHelper.getExtractName() + "`", throwable);

            logger.debug("Setting extract status to " + FAILED);
            setExtractionStatusIgnoreError(FAILED);

            throw new NoExtractCreatedException(throwable.getMessage());
        }
        return new AsyncResult<>("");
    }


}
