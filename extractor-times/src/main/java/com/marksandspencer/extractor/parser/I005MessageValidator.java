package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.exception.MessageValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class I005MessageValidator {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * Note: Common logic between different extractors.
     */
    public void validateMessage(final I005Message i005Message) {
        validateHeaderExists(i005Message);
        validatePayloadExists(i005Message);
    }

    /**
     * Note: Common logic between different extractors.
     */
    private void validateHeaderExists(final I005Message i005Message) {
        if (i005Message.getHeader() == null) {
            throw new MessageValidationException("Header is null for I005 message.");
        }
    }

    /**
     * Note: Common logic between different extractors.
     */
    private void validatePayloadExists(final I005Message i005Message) {

        if (i005Message.getPayload() == null) {
            throw new MessageValidationException("Payload is null for I005 message with header timestamp "
                    + (i005Message.getHeader() != null ? i005Message.getHeader().getCreatedAt() : null));
        }
    }

    /**
     * Note: Common logic between different extractors.
     */
    public boolean isValidSite(final I005Message.Site site) {

        if (site.getIntlLocNo1() == null || site.getIntLocNo2() == null || site.getIntLocNoInd() == null || site.getIntlLocNo1().matches("^0*$")) {
            logger.info("One or more mandatory parameters is missing/invalid in I005 Message. "
                            + "Not a site/location message. intlLocNo1 is {} intlLocNo2 is {} intLocNoInd is {}",
                    site.getIntlLocNo1(), site.getIntLocNo2(), site.getIntLocNoInd());
            return false;
        }
        return true;
    }

}
