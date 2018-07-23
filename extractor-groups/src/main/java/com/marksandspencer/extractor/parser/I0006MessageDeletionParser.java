package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


@Component
public class I0006MessageDeletionParser {

    private static final String DELETE_FLAG = "003";

    I0006MessageValidator i0006MessageValidator;

    @Autowired
    public I0006MessageDeletionParser(I0006MessageValidator i0006MessageValidator) {
        this.i0006MessageValidator = i0006MessageValidator;
    }

    public DeleteParseResultsWrapper parse(I0006Message i0006Message) {
        i0006MessageValidator.validateMessage(i0006Message);
        I0006Message.Clsmas03 clsmas03 = i0006Message.getPayload().getClsmas03();
        I0006Message.ZmdeClfmas01Ext001 zmdeClfmas01Ext001 = i0006Message.getPayload().getZmdeClfmas01Ext001();
        List<I0006Message.Idoc> consolidatedIdocList = new ArrayList();
        if (clsmas03 != null && CollectionUtils.isNotEmpty(clsmas03.getIdocList())) {
            consolidatedIdocList.addAll(clsmas03.getIdocList());
        }
        if (zmdeClfmas01Ext001 != null && CollectionUtils.isNotEmpty(zmdeClfmas01Ext001.getIdocList())) {
            consolidatedIdocList.addAll(zmdeClfmas01Ext001.getIdocList());
        }
        final DeleteParseResultsWrapper wrapper = new DeleteParseResultsWrapper();
        consolidatedIdocList.stream().filter(i0006MessageValidator::isValidLocationGroup)
                .filter(this::isLocationGroupToDelete)
                .forEach(idoc -> collectParseResultsToWrapper(idoc, wrapper));
        return wrapper;
    }

    private void collectParseResultsToWrapper(I0006Message.Idoc idoc, DeleteParseResultsWrapper wrapper) {
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        I0006Message.E1oclfm e1oclfm = idoc.getE1oclfm();
        if (e1klahm != null) {
            wrapper.getLocationGroupMasterIdList().add(e1klahm.getClazz());
        }
        if (e1oclfm != null) {
            wrapper.getLocationIdList().add(e1oclfm.getObjek());
        }
    }

    private boolean isLocationGroupToDelete(final I0006Message.Idoc idoc) {
        boolean isE1klahmToDelete = false;
        boolean isE1oclfmToDelete = false;
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        I0006Message.E1oclfm e1oclfm = idoc.getE1oclfm();
        if (e1klahm != null && StringUtils.endsWith(e1klahm.getMsgfn(), DELETE_FLAG)) {
            isE1klahmToDelete = true;
        }
        if (e1oclfm != null && StringUtils.endsWith(e1oclfm.getMsgfn(), DELETE_FLAG)) {
            isE1oclfmToDelete = true;
        }
        return (isE1klahmToDelete || isE1oclfmToDelete);
    }
}