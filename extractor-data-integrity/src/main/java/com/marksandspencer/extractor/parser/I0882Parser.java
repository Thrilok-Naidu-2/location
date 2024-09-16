package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.exception.DataIntegrityValidationException;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.helper.location.DataReconciliationHelper;
import com.marksandspencer.helper.location.ParserUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class I0882Parser {

    public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";

    private static final String LOGGING_FIELD_START_TIME = "startTime";

    private static final String LOGGING_FIELD_END_TIME = "endTime";

    private static final String INTERFACE_TYPE = "interfaceType";

    private static final String NOT_VALID_INTERFACE_FOR_LOCATION = "Ignoring message as interface type is not valid for location, ";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CommonUtils commonUtils;

    @Autowired
    @Qualifier("LocationDataIntegrityProcessor")
    DataIntegrityProcessor locationDataIntegrityProcessor;

    @Autowired
    ApplicationConfig applicationConfig;

    private Instant getLastUpdatedSource(final I0882Message i0882Message) {
        String createdAt = i0882Message.getHeader() != null ? i0882Message.getHeader().getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedAt", Instant.class);
    }

    private String getSourceTransactionId(final I0882Message i0882Message, final I0882Message.MdInterface mdInterface) {
        String iDocNum = ParserUtils.getMessageIDocNumber(i0882Message);
        String sourceTransactionId = mdInterface.getiDocType() + "_" + iDocNum;
        return sourceTransactionId;
    }

    /**
     * The DataIntegrityResult will be parsed using I0882Message.
     */
    public List<DataIntegrityResult> parseMessageToDataIntegrityResult(final I0882Message message) throws DataIntegrityValidationException {
        List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();
        try {
            final I0882Message.MdHeader mdHeader = ParserUtils.getMdHeaderFromI0882Message(message);
            if (null == mdHeader) {
                throw new DataIntegrityValidationException(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY);
            }
            if (!DataIntegrityConstants.ES_FRANCHISE_NAME.equals(mdHeader.getFranchiseName())) {
                throw new DataIntegrityValidationException(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID);
            }
            Instant startTime = DataReconciliationHelper.getRoundedInstantForDateTime(mdHeader.getStartTime(), DATETIME_PATTERN, LocalTime.MIN);
            Instant endTime = DataReconciliationHelper.getRoundedInstantForDateTime(mdHeader.getEndTime(), DATETIME_PATTERN, LocalTime.MAX);
            Duration duration = Duration.between(startTime, endTime);
            if (duration.toMillis() < 0 || duration.toDays() > DataIntegrityConstants.MAX_NO_OF_DAYS_FOR_IGNORING) {
                throw new DataIntegrityValidationException(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID);
            }

            if (!CollectionUtils.isEmpty(mdHeader.getMdInterfaces())) {
                mdHeader.getMdInterfaces().stream()
                        .map(mdInterface -> parseInterfaceToDataIntegrityResult(message, mdInterface, startTime, endTime))
                        .filter(Objects::nonNull)
                        .forEach(dataIntegrityResults::add);
            } else {
                throw new DataIntegrityValidationException(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY);
            }
            return dataIntegrityResults;
        } catch (Exception e) {
            throw e;
        }
    }

    private DataIntegrityResult parseInterfaceToDataIntegrityResult(final I0882Message message, final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {
        DataIntegrityResult dataIntegrityResult = null;
        String sourceTransactionId = getSourceTransactionId(message, mdInterface);
        try {
            if (DataIntegrityConstants.INTERFACE_I0005.equals(mdInterface.getInterfaceName())) {
                // below method will run db queries and compare mongo content and sap message content and share the differences for Loaction Data
                dataIntegrityResult = locationDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);
                MDC.put(LOGGING_FIELD_START_TIME, startTime.toString());
                MDC.put(LOGGING_FIELD_END_TIME, endTime.toString());
                MDC.put(INTERFACE_TYPE, mdInterface.getInterfaceName());
                dataIntegrityResult.setSourceTransactionId(sourceTransactionId);
                dataIntegrityResult.setStartTime(startTime);
                dataIntegrityResult.setEndTime(endTime);
                dataIntegrityResult.setLastUpdatedSource(getLastUpdatedSource(message));
                dataIntegrityResult.setOffset(MDC.get("offset"));
                if (!CollectionUtils.isEmpty(dataIntegrityResult.getAdditionalLocationsInSap())) {
                    logger.warn("Missing Location IDocs: {}", sourceTransactionId);
                }
                if (applicationConfig.isShouldEnableEventStreamRecon() && !CollectionUtils.isEmpty(dataIntegrityResult.getMissingLocationEvents())) {
                    logger.warn("Missing Location Events : {}", sourceTransactionId);
                }
                if (applicationConfig.isShouldEnableTimesEventStreamRecon() && !CollectionUtils.isEmpty(dataIntegrityResult.getMissingLocationTimesEvents())) {
                    logger.warn("Missing Location Times Events : {}", sourceTransactionId);
                }
                logger.info("DataIntegrityResult Created");
            } else {
                //Do not save if interfacetype is not of Location, i.e. (I0005)
                logger.warn(NOT_VALID_INTERFACE_FOR_LOCATION, mdInterface.getInterfaceName());
            }
        } catch (Exception e) {
            logger.error("Exception occured while processing Idoc {}", sourceTransactionId + e);
        } finally {
            MDC.remove(LOGGING_FIELD_START_TIME);
            MDC.remove(LOGGING_FIELD_END_TIME);
            MDC.remove(INTERFACE_TYPE);
        }
        return dataIntegrityResult;
    }

    public I0882Parser(final CommonUtils commonUtils, final DataIntegrityProcessor locationDataIntegrityProcessor, final ApplicationConfig applicationConfig) {
        this.commonUtils = commonUtils;
        this.locationDataIntegrityProcessor = locationDataIntegrityProcessor;
        this.applicationConfig = applicationConfig;
    }

}