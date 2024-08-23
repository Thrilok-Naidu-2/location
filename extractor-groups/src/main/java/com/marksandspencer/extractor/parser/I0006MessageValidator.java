package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.exception.MessageValidationException;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class I0006MessageValidator {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * Note: Common logic between different extractors.
     */
    public void validateMessage(final I0006Message i0006Message) {
        validateHeaderExists(i0006Message);
        validatePayload(i0006Message);
    }

    /**
     * Note: Common logic between different extractors.
     */
    private void validateHeaderExists(final I0006Message i0006Message) {
        if (i0006Message.getHeader() == null) {
            throw new MessageValidationException("Header is null for I0006 message.");
        }
    }

    /**
     * Note: Common logic between different extractors.
     */
    private void validatePayload(final I0006Message i0006Message) {

        if (i0006Message.getPayload() == null || (isClsMas03Null(i0006Message.getPayload())
                && isZmdeClfmas01Ext001Null(i0006Message.getPayload()))) {
            throw new MessageValidationException("Payload is null for I0006 message with header timestamp "
                    + (i0006Message.getHeader() != null ? i0006Message.getHeader().getCreatedAt() : null));
        }
    }

    private boolean isClsMas03Null(I0006Message.Payload payload) {
        return (payload.getClsmas03() == null || CollectionUtils.isEmpty(payload.getClsmas03().getIdocList()));
    }

    private boolean isZmdeClfmas01Ext001Null(I0006Message.Payload payload) {
        return (payload.getZmdeClfmas01Ext001() == null || CollectionUtils.isEmpty(payload.getZmdeClfmas01Ext001().getIdocList()));
    }

    public boolean isValidLocationGroup(I0006Message.Idoc idoc) {
        boolean isE1klahmValid = true;
        boolean isE1oclfmValid = true;
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        I0006Message.E10clfm e1oclfm = idoc.getE10clfm();
        if (e1klahm != null && e1klahm.getClazz() == null) {
            isE1klahmValid = false;
            logger.error("Group id is 'null'");
        }
        if (e1oclfm != null && e1oclfm.getObjek() == null) {
            logger.error("Location id is 'null'");
            isE1oclfmValid = false;
        }
        if (e1klahm == null && e1oclfm == null) {
            isE1klahmValid = false;
            isE1oclfmValid = false;
            logger.error("Group id and Location id are  'null'");
        }
        return (isE1klahmValid && isE1oclfmValid);
    }

    public boolean isValidIdoc(I0006Message.Idoc idoc) {
        boolean isE1klahmValid = true;
        boolean isE1oclfmValid = true;
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        I0006Message.E10clfm e1oclfm = idoc.getE10clfm();
        if (e1klahm != null && e1klahm.getClazz() == null) {
            isE1klahmValid = false;
            logger.error("Group id is 'null'");
        }
        if (e1oclfm != null && e1oclfm.getObjek() == null) {
            logger.error("Location id is 'null'");
            isE1oclfmValid = false;
        }
        if (e1klahm == null && e1oclfm == null) {
            isE1klahmValid = false;
            isE1oclfmValid = false;
            logger.error("Group id and Location id are  'null'");
        }
        return (isE1klahmValid && isE1oclfmValid);
    }

    public ParentGroupType getValidParentGroup(String parentGroupId) {
        try {
            return ParentGroupType.valueOf(parentGroupId);
        } catch (IllegalArgumentException iae) {
            logger.info("Ignoring Location group with invalid Parent Group Id" + parentGroupId);
            return null;
        }
    }
}
