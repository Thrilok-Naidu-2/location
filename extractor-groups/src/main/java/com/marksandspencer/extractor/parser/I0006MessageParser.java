package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrapper.CrudOperation;
import com.marksandspencer.extractor.domain.wrapper.GlnLocationGroupMessage;
import com.marksandspencer.extractor.domain.wrapper.LocationGroupMessage;
import com.marksandspencer.extractor.domain.wrapper.MessageWrapper;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class I0006MessageParser {

    Logger logger = LoggerFactory.getLogger(getClass());

    private static final String ADD_STATUS_FLAG = "1";

    private static final String DELETE_STATUS_FLAG = "2";

    private static final String DELETE_FLAG = "003";

    private static final String[] CREATE_UPDATE_FLAGS = {"004", "005", "009"};

    public static final String CREATED_TIMESTAMP = "createdTimestamp";

    private I0006MessageValidator i0006MessageValidator;

    private CommonUtils commonUtils;

    @Autowired
    public I0006MessageParser(I0006MessageValidator i0006MessageValidator, CommonUtils commonUtils) {
        this.i0006MessageValidator = i0006MessageValidator;
        this.commonUtils = commonUtils;
    }

    public MessageWrapper parseData(I0006Message i0006Message) {
        i0006MessageValidator.validateMessage(i0006Message);
        I0006Message.Clsmas03 clsmas03 = i0006Message.getPayload().getClsmas03();
        I0006Message.ZmdeClfmas01Ext001 zmdeClfmas01Ext001 = i0006Message.getPayload().getZmdeClfmas01Ext001();
        MessageWrapper messageWrapper = new MessageWrapper();
        if (clsmas03 != null && CollectionUtils.isNotEmpty(clsmas03.getIdocList())) {
            clsmas03.getIdocList().stream().filter(i0006MessageValidator::isValidLocationGroupOrIdoc)
                    .forEach(idoc -> collectLocationGroupMessageToWrapper(idoc, messageWrapper));
        }
        if (zmdeClfmas01Ext001 != null && CollectionUtils.isNotEmpty(zmdeClfmas01Ext001.getIdocList())) {
            Instant sourceUpdatedTime = retrieveMessageTimestamp(i0006Message.getHeader());
            zmdeClfmas01Ext001.getIdocList().stream().filter(i0006MessageValidator::isValidLocationGroupOrIdoc)
                    .forEach(idoc -> collectGlnLocationGroupMessageToWrapper(idoc, sourceUpdatedTime, messageWrapper));
        }
        if (CollectionUtils.isEmpty(messageWrapper.getLocationGroupMessageList()) && CollectionUtils.isEmpty(messageWrapper.getGlnLocationGroupMessageList())) {
            String retrieveMessage = retrieveMessageId(i0006Message.getHeader());
            logger.error("The I006 message with message Id {} and timestamp {} doesn't contain valid IDOC data to parse", retrieveMessage, retrieveMessageTimestamp(i0006Message.getHeader()));
        }
        return messageWrapper;
    }

    private void collectLocationGroupMessageToWrapper(I0006Message.Idoc idoc, MessageWrapper wrapper) {
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        if (e1klahm != null) {
            LocationGroupMessage locationGroupMessage = new LocationGroupMessage();
            locationGroupMessage.setLocationGroupId((String) this.commonUtils.requiredFieldConversion(e1klahm.getClazz(), "groupId"));
            String parentGroupId = (String) this.commonUtils.requiredFieldConversion(e1klahm.getKlagr(), "parentGroupId");
            ParentGroupType parentGroupType = this.i0006MessageValidator.getValidParentGroup(parentGroupId);
            if (parentGroupType == null) {
                return;
            } else {
                locationGroupMessage.setParentGroupId(parentGroupType);
            }
            if (CollectionUtils.isNotEmpty(e1klahm.getE1sworm())) {
                locationGroupMessage.setLocationGroupName((String) this.commonUtils.requiredFieldConversion(getGroupName(e1klahm), "name"));
            } else {
                locationGroupMessage.setLocationGroupName(LoggingConstants.STRING_NOT_DEFINED);
                LoggingConstants.logRequiredAttributeMsg("groupName");
            }
            setOperationFlag(locationGroupMessage, e1klahm.getMsgfn());
            wrapper.getLocationGroupMessageList().add(locationGroupMessage);
        }
    }

    private String getGroupName(I0006Message.E1klahm e1klahm) {

        String groupName = "";
        Optional<I0006Message.E1sworm> e1swormOptional = e1klahm.getE1sworm().stream()
                .filter(e1sworm -> StringUtils.equals(e1sworm.getSprasIso(), "EN")
                        && StringUtils.equals(e1sworm.getKlpos(), "01")).findFirst();

        if (e1swormOptional.isPresent()) {
            groupName = e1swormOptional.get().getKschl();
        }
        return groupName;
    }

    private void collectGlnLocationGroupMessageToWrapper(I0006Message.Idoc idoc, Instant sourceUpdatedTime, MessageWrapper wrapper) {
        I0006Message.E10clfm e10clfm = idoc.getE10clfm();
        if (e10clfm != null && CollectionUtils.isNotEmpty(e10clfm.getE1ksskmList())) {
            GlnLocationGroupMessage gLnLocationGroupMessage = new GlnLocationGroupMessage();
            gLnLocationGroupMessage.setGln((String) this.commonUtils.requiredFieldConversion(e10clfm.getObjek(), "id"));
            List<LocationGroupMessage> locationGroupMessageList = new ArrayList<>();
            for (I0006Message.E1ksskm e1ksskm : e10clfm.getE1ksskmList()) {
                LocationGroupMessage locationGroupMessage = new LocationGroupMessage();
                locationGroupMessage.setLocationGroupId(e1ksskm.getClazz());
                locationGroupMessage.setLastUpdatedSource(sourceUpdatedTime);
                if (e1ksskm.getZ1mdE1ksskm001() != null) {
                    String parentGroupId = (String) this.commonUtils.requiredFieldConversion(e1ksskm.getZ1mdE1ksskm001().getKlagr(), "parentGroupId");
                    ParentGroupType parentGroupType = this.i0006MessageValidator.getValidParentGroup(parentGroupId);
                    if (parentGroupType == null) {
                        continue;
                    }
                    locationGroupMessage.setParentGroupId(parentGroupType);
                } else {
                    LoggingConstants.logRequiredAttributeMsg("locationGroup");
                    continue;
                }
                setOperationFlag(locationGroupMessage, e1ksskm.getMsgfn());
                setStatusFlag(locationGroupMessage, e1ksskm.getStatu());
                locationGroupMessageList.add(locationGroupMessage);
            }
            gLnLocationGroupMessage.setLocationGroupMessageList(locationGroupMessageList);
            gLnLocationGroupMessage.setLastUpdatedSource(sourceUpdatedTime);
            String operation = (String) this.commonUtils.requiredFieldConversion(e10clfm.getMsgfn(), "operation");
            wrapper.getGlnLocationGroupMessageList().add(getGLnLocationGroupMessage(operation, gLnLocationGroupMessage));
        }
    }

    private GlnLocationGroupMessage getGLnLocationGroupMessage(String operation, GlnLocationGroupMessage gLnLocationGroupMessage) {

        if (DELETE_FLAG.equals(operation)) {
            gLnLocationGroupMessage.setOperation(CrudOperation.DELETE);
        } else if (ArrayUtils.contains(CREATE_UPDATE_FLAGS, operation)) {
            gLnLocationGroupMessage.setOperation(CrudOperation.CREATE_UPDATE);
        } else {
            gLnLocationGroupMessage.setOperation(CrudOperation.UNDEFINED);
        }

        return gLnLocationGroupMessage;
    }

    private void setOperationFlag(LocationGroupMessage locationGroupMessage, String crudFlag) {
        if (DELETE_FLAG.equals(crudFlag)) {
            locationGroupMessage.setOperation(CrudOperation.DELETE);
        } else if (ArrayUtils.contains(CREATE_UPDATE_FLAGS, crudFlag)) {
            locationGroupMessage.setOperation(CrudOperation.CREATE_UPDATE);
        } else {
            locationGroupMessage.setOperation(CrudOperation.UNDEFINED);
        }
    }

    private void setStatusFlag(LocationGroupMessage locationGroupMessage, String statusFlag) {
        if (DELETE_STATUS_FLAG.equals(statusFlag)) {
            locationGroupMessage.setStatus(CrudOperation.DELETE);
        } else if (ADD_STATUS_FLAG.equals(statusFlag)) {
            locationGroupMessage.setStatus(CrudOperation.CREATE_UPDATE);
        } else {
            locationGroupMessage.setStatus(CrudOperation.UNDEFINED);
        }
    }

    public Map<String, Object> parseMetaData(I0006Message message) {
        Map<String, Object> metaDataMap = new HashMap<>(3);
        metaDataMap.put(CREATED_TIMESTAMP, retrieveMessageTimestamp(message.getHeader()));
        metaDataMap.put("messageId", retrieveMessageId(message.getHeader()));
        return metaDataMap;
    }

    private Instant retrieveMessageTimestamp(I0006Message.Header header) {
        String createdAt = header != null ? header.getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, CREATED_TIMESTAMP, Instant.class);
    }

    private String retrieveMessageId(final I0006Message.Header header) {
        String messageId = header != null ? header.getMessageId() : null;
        return (String) commonUtils.requiredFieldConversion(messageId, "messageId");
    }
}