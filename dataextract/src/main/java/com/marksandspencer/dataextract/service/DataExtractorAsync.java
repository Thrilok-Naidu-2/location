package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;

public class DataExtractorAsync<T> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public final MongoRepository<T, ? extends Serializable> repository;

    public final BlobManager blobManager;

    public final ExtractUtility extractUtility;

    public final DataExtractStatusHelper statusHelper;

    public static final int WAITING_TIME_MS = 300000; //5 MIN

    public static final int SLEEPING_TIME_MS = 5000; // 5 Seconds

    public DataExtractorAsync(
            final MongoRepository<T, ? extends Serializable> repository,
            final BlobManager blobManager,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper) {
        this.repository = repository;
        this.blobManager = blobManager;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
    }

    @Async
    public Future<String> startFullDataExtractAsync() {
        //Please note that the STARTED status need to be set by the client before calling this method.
        //The reason is to be able to return the right status and timing information in the response to the client
        //that would not be easily achievable if the status is set in this method.
        try {
            logger.debug("Getting all documents for extract");
            final List<T> entities = repository.findAll();

            logger.debug("Creating JSON file for extract");
            final String jsonExtract = extractUtility.createJsonFile(entities);

            logger.debug("Uploading JSON file to blob store");
            blobManager.uploadFileAndWaitForCompletion(jsonExtract, WAITING_TIME_MS, SLEEPING_TIME_MS);

            logger.debug("Setting extract status to {}", COMPLETED);
            statusHelper.setExtractionStatus(COMPLETED);

            logger.info("Extract uploaded. Number of documents in the extract : {}", entities.size());

        } catch (InterruptedException exception) {
            setExtractionStatusIgnoreError(FAILED);
            Thread.currentThread().interrupt();
            throw new NoExtractCreatedException("Extraction failed for `" + statusHelper.getExtractName() + "`" + exception.getMessage());
        } catch (Exception exception) {
            setExtractionStatusIgnoreError(FAILED);
            throw new NoExtractCreatedException("Extraction failed for `" + statusHelper.getExtractName() + "`" + exception.getMessage());
        }
        return new AsyncResult<>("");
    }

    /**
     * Attempts to save the status but ignores any kind of exception in case of failure.
     * Should be used only when trying to save the state for a previous error
     * and therefore enough to report the original error.
     */
    protected void setExtractionStatusIgnoreError(final ExtractStatus status) {
        try {
            logger.debug("Setting extract status to {}", status);
            statusHelper.setExtractionStatus(status);
        } catch (Exception exception) {
            logger.warn("Failed to set extract status to `{}", status + "` for extract `" + statusHelper.getExtractName() + "`");
        }
    }

}
