package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.excption.IDocProcessingException;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.helper.location.DataReconciliationHelper;
import com.marksandspencer.helper.location.ParserUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import jakarta.validation.ValidationException;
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

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CommonUtils commonUtils;

    @Autowired
    @Qualifier("LocationGroupsDataIntegrityProcessor")
    DataIntegrityProcessor locationDataIntegrityProcessor;

    private Instant getLastUpdatedSource(final I0882Message i0882Message) {
        String createdAt = i0882Message.getHeader() != null ? i0882Message.getHeader().getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedAt", Instant.class);
    }

    private String getSourceTransactionId(final I0882Message i0882Message, final I0882Message.MdInterface mdInterface) {
        String iDocNum = ParserUtils.getMessageIDocNumber(i0882Message);
        String sourceTransactionId = mdInterface.getIdocType() + "_" + iDocNum;
        return sourceTransactionId;
    }

    /**
     * The DataIntegrityResult will be parsed using I0882Message.
     */
    public List<DataIntegrityResult> parseMessageToDataIntegrityResult(final I0882Message message) throws ValidationException {
        List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();
        try {
            final I0882Message.MdHeader mdHeader = ParserUtils.getMdHeaderFromI0882Message(message);
            if (null == mdHeader) {
                throw new ValidationException(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY);
            }
            if (!DataIntegrityConstants.ES_FRANCHISE_NAME.equals(mdHeader.getFranchiseName())) {
                throw new ValidationException(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID);
            }
            Instant startTime = DataReconciliationHelper.getRoundedInstantForDateTime(mdHeader.getStartTime(), DATETIME_PATTERN, LocalTime.MIN);
            Instant endTime = DataReconciliationHelper.getRoundedInstantForDateTime(mdHeader.getEndTime(), DATETIME_PATTERN, LocalTime.MAX);
            Duration duration = Duration.between(startTime, endTime);
            if (duration.toMillis() < 0 || duration.toDays() > DataIntegrityConstants.MAX_NO_OF_DAYS_FOR_IGNORING) {
                throw new ValidationException(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID);
            }

            if (!CollectionUtils.isEmpty(mdHeader.getMdInterfaces())) {
                mdHeader.getMdInterfaces().stream()
                        .map(mdInterface -> parseInterfaceToDataIntegrityResult(message, mdInterface, startTime, endTime))
                        .filter(Objects::nonNull)
                        .forEach(dataIntegrityResults::add);
            } else {
                throw new ValidationException(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY);
            }
            return dataIntegrityResults;
        } catch (ValidationException e) {
            throw e;
        }
    }

    private DataIntegrityResult parseInterfaceToDataIntegrityResult(final I0882Message message, final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {
        DataIntegrityResult dataIntegrityResult = null;

        String sourceTransactionId = getSourceTransactionId(message, mdInterface);
        try {
            if (DataIntegrityConstants.INTERFACE_I0006.equals(mdInterface.getInterfaceName())) {

                dataIntegrityResult = new DataIntegrityResult();

                if (mdInterface.getMessageType().equals("CLFMAS") && mdInterface.getIdocType().equals("CLFMAS01")) {
                    dataIntegrityResult = locationDataIntegrityProcessor.getDataintegrityResultforClfmas(message, mdInterface, startTime, endTime);
                }

                if (mdInterface.getMessageType().equals("CLSMAS") && mdInterface.getIdocType().equals("CLSMAS03")) {
                    dataIntegrityResult = locationDataIntegrityProcessor.getDataintegrityResultforClsmas(message, mdInterface, startTime, endTime);
                }

                MDC.put(LOGGING_FIELD_START_TIME, startTime.toString());
                MDC.put(LOGGING_FIELD_END_TIME, endTime.toString());
                MDC.put(INTERFACE_TYPE, mdInterface.getInterfaceName());
                dataIntegrityResult.setSourceTransactionId(sourceTransactionId);
                dataIntegrityResult.setStartTime(startTime);
                dataIntegrityResult.setEndTime(endTime);
                dataIntegrityResult.setMessageId(message.getHeader().getMessageId());
                dataIntegrityResult.setMessageType(mdInterface.getMessageType());
                dataIntegrityResult.setIdocType(mdInterface.getIdocType());
                logIfMissingLocationGroupOccurs(dataIntegrityResult);
                dataIntegrityResult.setOffset(MDC.get("offset"));
                logger.debug("DataIntegrityResult Created");
            }

            //do not save if interfacetype is not I0006

        } catch (Exception e) {
            logger.error("Exception occured while processing Idoc {}", sourceTransactionId + e);
            throw new IDocProcessingException("Exception occured while processing Idoc");
        }
        return dataIntegrityResult;
    }

    private void logIfMissingLocationGroupOccurs(DataIntegrityResult dataIntegrityResult) {
        String sourceTransactionId = dataIntegrityResult.getSourceTransactionId();
        if (!CollectionUtils.isEmpty(dataIntegrityResult.getMissingLocationGroupEvents())) {
            logger.warn("Missing Location Group Events in : {}", sourceTransactionId);
        }
        if (!CollectionUtils.isEmpty(dataIntegrityResult.getMissingIDOCsInES())) {
            if (!CollectionUtils.isEmpty(dataIntegrityResult.getMissingSiteIdsInES())) {
                logger.warn("Missing Site Ids in : {}", sourceTransactionId);
            }
            if (!CollectionUtils.isEmpty(dataIntegrityResult.getMissingGroupNameDescriptionInES())) {
                logger.warn("Missing Group Name Description In ES in : {}", sourceTransactionId);
            }
        }
    }

    public I0882Parser(final CommonUtils commonUtils, final DataIntegrityProcessor locationDataIntegrityProcessor) {
        this.commonUtils = commonUtils;
        this.locationDataIntegrityProcessor = locationDataIntegrityProcessor;
    }

}