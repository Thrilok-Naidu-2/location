package com.marksandspencer.extractor.handler.factory;

import com.marksandspencer.extractor.domain.kafka.FullDocument;
import com.marksandspencer.extractor.domain.kafka.Id;
import com.marksandspencer.extractor.domain.kafka.InputEvent;

public class InputEventFactory {

    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

    public static InputEvent buildInputEvent() {

        FullDocument location = LocationFactory.getLocation_001();
        InputEvent inputEvent = new InputEvent();

        Id id = new Id();
        id.setData(ID);

        inputEvent.setId(id);
        inputEvent.setFullDocument(location);

        return inputEvent;
    }
}
